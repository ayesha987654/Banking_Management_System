package com.bms.model;

import java.math.BigDecimal;

public class SavingsAccount extends BankAccount {

    private BigDecimal minimumBalance;

    public SavingsAccount(int accountId, String accountNumber,
                          Customer customer, BigDecimal balance,
                          String status, BigDecimal minimumBalance) {

        super(accountId, accountNumber, customer, balance, status);

        this.minimumBalance = minimumBalance;
    }

    public BigDecimal getMinimumBalance() {
        return minimumBalance;
    }

    public void setMinimumBalance(BigDecimal minimumBalance) {
        this.minimumBalance = minimumBalance;
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    public boolean canWithdraw(BigDecimal amount) {
        return balance.subtract(amount).compareTo(minimumBalance) >= 0;
    }
}
