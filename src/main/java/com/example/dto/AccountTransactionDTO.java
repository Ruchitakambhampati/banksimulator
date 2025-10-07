package com.example.dto;

import com.example.model.Transaction;
import java.util.List;

public class AccountTransactionDTO {
    private Long accountId;
    private String accountType;
    private String bankName;
    private String branch;
    private Double balance;
    private List<Transaction> transactions;

    public AccountTransactionDTO(Long accountId, String accountType, String bankName,
                                 String branch, Double balance, List<Transaction> transactions) {
        this.accountId = accountId;
        this.accountType = accountType;
        this.bankName = bankName;
        this.branch = branch;
        this.balance = balance;
        this.transactions = transactions;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }
}
