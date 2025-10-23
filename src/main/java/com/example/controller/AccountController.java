package com.example.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.AccountDTO;
import com.example.dto.AccountRequest;
import com.example.model.Account;
import com.example.service.AccountService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private static final Logger logger = LoggerFactory.getLogger(AccountController.class);
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    
    @PostMapping("/create")
    public ResponseEntity<?> createAccount(@Valid @RequestBody AccountRequest request) {
        logger.info("POST /accounts/create called");
        try {
            String message = accountService.createAccount(request);
            return ResponseEntity.ok().body(new MessageResponse(message));
        } catch (Exception e) {
            logger.error("Error creating account: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new MessageResponse("Failed to create account"));
        }
    }

    
    @GetMapping("/get/{id}")
    public ResponseEntity<?> getAccountById(@PathVariable Long id) {
        logger.info("GET /accounts/get/{} called", id);
        Account account = accountService.getAccountById(id);
        if (account == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse("Account not found with id " + id));
        }
        return ResponseEntity.ok(mapToDTO(account));
    }

   
    @GetMapping("/getAll")
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        logger.info("GET /accounts/getAll called");
        List<Account> accounts = accountService.getAllAccounts();
        List<AccountDTO> dtoList = accounts.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AccountDTO>> getAccountsByCustomer(@PathVariable Integer customerId) {
    logger.info("GET /accounts/customer/{} called", customerId);
    try {
        List<AccountDTO> dtoList = accountService.getAllAccounts().stream()
            .filter(a -> a.getCustomer() != null && a.getCustomer().getCustomerId() != null
                && a.getCustomer().getCustomerId().equals(customerId))
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    } catch (Exception e) {
        logger.error("Error in getAccountsByCustomer: {}", e.getMessage(), e);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(List.of(new AccountDTO(0L, "", "", "", "", 0.0, "", "", "", "", 0.0, null)));
    }
    }

   
    @PutMapping("/update/{id}/balance")
    public ResponseEntity<?> updateBalance(
            @PathVariable Long id,
            @RequestParam @PositiveOrZero(message = "Balance cannot be negative") double newBalance) {
        logger.info("PUT /accounts/update/{}/balance called with newBalance={}", id, newBalance);
        try {
            boolean success = accountService.updateBalance(id, newBalance);
            if (success) {
                return ResponseEntity.ok(new MessageResponse("Balance updated successfully"));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Account not found with id " + id));
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

   
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteAccount(@PathVariable Long id) {
        logger.info("DELETE /accounts/delete/{} called", id);
        try {
            boolean success = accountService.deleteAccount(id);
            if (success) {
                return ResponseEntity.ok(new MessageResponse("Account deleted successfully"));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Account not found with id " + id));
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    
    private AccountDTO mapToDTO(Account account) {
        return new AccountDTO(
                account.getAccountId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBankName(),
                account.getBranch(),
                account.getBalance(),
                account.getStatus(),
                account.getNameOnAccount(),
                account.getIfscCode(),
                account.getPhoneLinkedWithBank(),
                account.getSavingAmount(),
                account.getCustomer() != null ? account.getCustomer().getCustomerId() : null
        );
    }

    
    public static class MessageResponse {
        private String message;
        public MessageResponse(String message) { this.message = message; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }
}

