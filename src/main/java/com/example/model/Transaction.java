package com.example.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "transaction_details")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;

    @Column(unique = true)
    private String utrNumber;

    private LocalDateTime dateOfTransaction;
    private Double transactionAmount;
    private LocalDateTime debitedDate;
    private Double balanceAmount;
    private String description;
    private String modifiedBy;
    private String receiverBy;

    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    private ModeOfTransaction modeOfTransaction;

    
    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

   
    public Transaction() {}

    public Transaction(String utrNumber, LocalDateTime dateOfTransaction, Double transactionAmount,
                       LocalDateTime debitedDate, Double balanceAmount, String description,
                       String modifiedBy, String receiverBy, TransactionType transactionType,
                       ModeOfTransaction modeOfTransaction, Account account) {
        this.utrNumber = utrNumber;
        this.dateOfTransaction = dateOfTransaction;
        this.transactionAmount = transactionAmount;
        this.debitedDate = debitedDate;
        this.balanceAmount = balanceAmount;
        this.description = description;
        this.modifiedBy = modifiedBy;
        this.receiverBy = receiverBy;
        this.transactionType = transactionType;
        this.modeOfTransaction = modeOfTransaction;
        this.account = account;
    }

 
    public Long getTransactionId() { return transactionId; }
    public void setTransactionId(Long transactionId) { this.transactionId = transactionId; }

    public String getUtrNumber() { return utrNumber; }
    public void setUtrNumber(String utrNumber) { this.utrNumber = utrNumber; }

    public LocalDateTime getDateOfTransaction() { return dateOfTransaction; }
    public void setDateOfTransaction(LocalDateTime dateOfTransaction) { this.dateOfTransaction = dateOfTransaction; }

    public Double getTransactionAmount() { return transactionAmount; }
    public void setTransactionAmount(Double transactionAmount) { this.transactionAmount = transactionAmount; }

    public LocalDateTime getDebitedDate() { return debitedDate; }
    public void setDebitedDate(LocalDateTime debitedDate) { this.debitedDate = debitedDate; }

    public Double getBalanceAmount() { return balanceAmount; }
    public void setBalanceAmount(Double balanceAmount) { this.balanceAmount = balanceAmount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getModifiedBy() { return modifiedBy; }
    public void setModifiedBy(String modifiedBy) { this.modifiedBy = modifiedBy; }

    public String getReceiverBy() { return receiverBy; }
    public void setReceiverBy(String receiverBy) { this.receiverBy = receiverBy; }

    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }

    public ModeOfTransaction getModeOfTransaction() { return modeOfTransaction; }
    public void setModeOfTransaction(ModeOfTransaction modeOfTransaction) { this.modeOfTransaction = modeOfTransaction; }
    public Long getAccountId() {
    return account != null ? account.getAccountId() : null;
}
public void setAccountId(Long accountId) {
    if (this.account == null) {
        this.account = new Account();
    }
    this.account.setAccountId(accountId);
}

}
