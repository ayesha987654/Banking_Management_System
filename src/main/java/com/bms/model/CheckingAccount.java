package com.bms.model;

import java.math.BigDecimal;

public class CheckingAccount extends BankAccount {

    private BigDecimal overdraftLimit;

    public CheckingAccount(int accountId, String accountNumber,
                           Customer customer, BigDecimal balance,
                           String status, BigDecimal overdraftLimit) {

        super(accountId, accountNumber, customer, balance, status);

        this.overdraftLimit = overdraftLimit;
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    public void setOverdraftLimit(BigDecimal overdraftLimit) {
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public String getAccountType() {
        return "CHECKING";
    }

    public boolean canWithdraw(BigDecimal amount) {
        BigDecimal availableBalance = balance.add(overdraftLimit);

        return availableBalance.compareTo(amount) >= 0;
    }
}
