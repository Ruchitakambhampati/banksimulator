package com.example.service;

import java.io.ByteArrayInputStream;
import java.util.List;

import com.example.model.Transaction;

public interface TransactionService {

    Transaction transfer(String senderAccountNumber, String receiverAccountNumber, Double amount, String pin);

    List<Transaction> getTransactionsByAccountNumber(String accountNumber);

    ByteArrayInputStream exportTransactionsToExcel(String accountNumber);
}

