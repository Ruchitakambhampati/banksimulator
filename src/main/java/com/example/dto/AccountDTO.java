package com.example.dto;

public class AccountDTO {

    private Long accountId;
    private String accountNumber;
    private String accountType;
    private String bankName;
    private String branch;
    private Double balance;
    private String status;
    private String nameOnAccount;
    private String ifscCode;
    private String phoneLinkedWithBank;
    private Double savingAmount;
    private Integer customerId;

    // Constructor
    public AccountDTO(Long accountId, String accountNumber, String accountType, String bankName,
                  String branch, double balance, String status, String nameOnAccount,
                  String ifscCode, String phoneLinkedWithBank, double savingAmount, Integer customerId) {
    this.accountId = accountId;
    this.accountNumber = accountNumber;
    this.accountType = accountType;
    this.bankName = bankName;
    this.branch = branch;
    this.balance = balance;
    this.status = status;
    this.nameOnAccount = nameOnAccount;
    this.ifscCode = ifscCode;
    this.phoneLinkedWithBank = phoneLinkedWithBank;
    this.savingAmount = savingAmount;
    this.customerId = customerId;
}

    // Getters & Setters
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public Double getBalance() { return balance; }
    public void setBalance(Double balance) { this.balance = balance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNameOnAccount() { return nameOnAccount; }
    public void setNameOnAccount(String nameOnAccount) { this.nameOnAccount = nameOnAccount; }

    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }

    public String getPhoneLinkedWithBank() { return phoneLinkedWithBank; }
    public void setPhoneLinkedWithBank(String phoneLinkedWithBank) { this.phoneLinkedWithBank = phoneLinkedWithBank; }

    public Double getSavingAmount() { return savingAmount; }
    public void setSavingAmount(Double savingAmount) { this.savingAmount = savingAmount; }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
}
