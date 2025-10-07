package com.example.controller;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public ResponseEntity<Transaction> transfer(@RequestBody Map<String, Object> payload) {
        String senderAccNum = payload.get("senderAccountNumber").toString();
        String receiverAccNum = payload.get("receiverAccountNumber").toString();
        Double amount = Double.valueOf(payload.get("amount").toString());

        Transaction transaction = transactionService.transfer(senderAccNum, receiverAccNum, amount);
        return ResponseEntity.ok(transaction);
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
