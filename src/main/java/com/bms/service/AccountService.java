
package com.bms.service;

import com.bms.dao.AccountDAO;
import com.bms.model.*;

import java.math.BigDecimal;
import java.sql.SQLException;

public class AccountService {

    private final AccountDAO accountDAO = new AccountDAO();

    public boolean createAccount(BankAccount account)
            throws SQLException {

        if (account == null) {
            throw new IllegalArgumentException("Account cannot be empty.");
        }

        if (account.getCustomer() == null ||
                account.getCustomer().getCustomerId() <= 0) {
            throw new IllegalArgumentException("Valid customer is required.");
        }

        if (account.getBalance() == null ||
                account.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid opening balance.");
        }

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException(
                    "New accounts must have ACTIVE status.");
        }

        if (account instanceof SavingsAccount) {

            SavingsAccount savings = (SavingsAccount) account;

            if (savings.getMinimumBalance() == null ||
                    savings.getMinimumBalance().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Invalid minimum balance.");
            }

            if (account.getBalance().compareTo(
                    savings.getMinimumBalance()) < 0) {
                throw new IllegalArgumentException(
                        "Opening balance is below minimum balance.");
            }

        } else if (account instanceof CheckingAccount) {

            CheckingAccount checking = (CheckingAccount) account;

            if (checking.getOverdraftLimit() == null ||
                    checking.getOverdraftLimit().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Invalid overdraft limit.");
            }

        } else {
            throw new IllegalArgumentException("Unsupported account type.");
        }

        return accountDAO.addAccount(account);
    }

    public BankAccount getAccount(String accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Account number is required.");
        }

        return accountDAO.getAccountByNumber(accountNumber);
    }

    public boolean freezeAccount(int accountId) throws SQLException {
        return updateAccountStatus(accountId, "FROZEN");
    }

    public boolean closeAccount(int accountId) throws SQLException {
        return updateAccountStatus(accountId, "CLOSED");
    }

    public boolean activateAccount(int accountId) throws SQLException {

        if (accountId <= 0) {
            throw new IllegalArgumentException("Invalid account ID.");
        }

        BankAccount account = accountDAO.getAccountById(accountId);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        if (!"FROZEN".equals(account.getStatus())) {
            throw new IllegalStateException(
                    "Only frozen accounts can be activated.");
        }

        return accountDAO.updateStatus(accountId, "ACTIVE");
    }

    private boolean updateAccountStatus(int accountId, String status)
            throws SQLException {

        if (accountId <= 0) {
            throw new IllegalArgumentException("Invalid account ID.");
        }

        BankAccount account = accountDAO.getAccountById(accountId);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException(
                    "Only active accounts can be frozen or closed.");
        }

        return accountDAO.updateStatus(accountId, status);
    }

    public boolean canWithdraw(BankAccount account, BigDecimal amount) {

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException(
                    "Account is not active.");
        }

        if (account instanceof SavingsAccount) {
            return ((SavingsAccount) account).canWithdraw(amount);
        }

        if (account instanceof CheckingAccount) {
            return ((CheckingAccount) account).canWithdraw(amount);
        }

        return false;
    }
}
