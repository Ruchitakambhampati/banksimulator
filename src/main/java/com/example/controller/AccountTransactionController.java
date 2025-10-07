package com.example.controller;

import com.example.dto.AccountTransactionDTO;
import com.example.service.AccountTransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
public class AccountTransactionController {

    private final AccountTransactionService accountTransactionService;

    public AccountTransactionController(AccountTransactionService accountTransactionService) {
        this.accountTransactionService = accountTransactionService;
    }

    @GetMapping("/{accountId}/with-transactions")
    public ResponseEntity<AccountTransactionDTO> getAccountWithTransactions(@PathVariable Long accountId) {
        return ResponseEntity.ok(accountTransactionService.getAccountWithTransactions(accountId));
    }
}

