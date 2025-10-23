package com.example.controller;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.model.Transaction;
import com.example.service.TransactionService;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    
    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody Map<String, Object> payload) {
        String senderAccNum = payload.get("senderAccountNumber").toString();
        String receiverAccNum = payload.get("receiverAccountNumber").toString();
        Double amount = Double.valueOf(payload.get("amount").toString());
        String pin = payload.get("pin").toString();

        try {
            Transaction transaction = transactionService.transfer(senderAccNum, receiverAccNum, amount, pin);
            return ResponseEntity.ok(transaction);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable String accountNumber) {
        return ResponseEntity.ok(transactionService.getTransactionsByAccountNumber(accountNumber));
    }

    @GetMapping("/export/{accountNumber}")
    public ResponseEntity<byte[]> exportTransactions(@PathVariable String accountNumber) {
        ByteArrayInputStream stream = transactionService.exportTransactionsToExcel(accountNumber);
        String fileName = "transactions_" + accountNumber + ".xlsx";
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=" + fileName)
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(stream.readAllBytes());
    }
}


