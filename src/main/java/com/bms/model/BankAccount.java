package com.bms.model;

import java.math.BigDecimal;

public abstract class BankAccount {

    protected int accountId;
    protected String accountNumber;
    protected Customer customer;
    protected BigDecimal balance;
    protected String status;

    public BankAccount(int accountId, String accountNumber,
                       Customer customer, BigDecimal balance,
                       String status) {

        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.customer = customer;
        this.balance = balance;
        this.status = status;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getStatus() {
        return status;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public abstract String getAccountType();
}
