package com.bms.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private long transactionId;
    private int accountId;
    private Integer relatedAccountId;
    private String transactionType;
    private BigDecimal amount;
    private BigDecimal resultingBalance;
    private String description;
    private LocalDateTime transactionDate;

    public Transaction(long transactionId, int accountId,
                       Integer relatedAccountId, String transactionType,
                       BigDecimal amount, BigDecimal resultingBalance,
                       String description, LocalDateTime transactionDate) {

        this.transactionId = transactionId;
        this.accountId = accountId;
        this.relatedAccountId = relatedAccountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.resultingBalance = resultingBalance;
        this.description = description;
        this.transactionDate = transactionDate;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public int getAccountId() {
        return accountId;
    }

    public Integer getRelatedAccountId() {
        return relatedAccountId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getResultingBalance() {
        return resultingBalance;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }
}
