package com.bms.service;

import com.bms.DatabaseConnection;
import com.bms.dao.AccountDAO;
import com.bms.dao.TransactionDAO;
import com.bms.model.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class TransactionService {

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    private static final BigDecimal OVERDRAFT_FEE =
            new BigDecimal("50.00");

    public void deposit(String accountNumber, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                BankAccount account =
                        accountDAO.getAccountByNumber(connection, accountNumber);

                validateActiveAccount(account);

                BigDecimal newBalance = account.getBalance().add(amount);

                if (!accountDAO.updateBalance(
                        connection, account.getAccountId(), newBalance)) {
                    throw new SQLException("Deposit balance update failed.");
                }

                saveTransaction(connection, account, null,
                        "DEPOSIT", amount, newBalance, "Cash deposit");

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public void withdraw(String accountNumber, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                BankAccount account =
                        accountDAO.getAccountByNumber(connection, accountNumber);

                validateActiveAccount(account);

                if (account instanceof SavingsAccount) {

                    if (!((SavingsAccount) account).canWithdraw(amount)) {
                        throw new IllegalStateException(
                                "Minimum balance requirement not satisfied.");
                    }

                } else if (account instanceof CheckingAccount) {

                    BigDecimal available =
                            account.getBalance().add(
                                    ((CheckingAccount) account).getOverdraftLimit());

                    if (amount.compareTo(available) > 0) {
                        throw new IllegalStateException(
                                "Overdraft limit exceeded.");
                    }
                }

                BigDecimal newBalance = account.getBalance().subtract(amount);

                if (account instanceof CheckingAccount &&
                        newBalance.compareTo(BigDecimal.ZERO) < 0) {

                    newBalance = newBalance.subtract(OVERDRAFT_FEE);
                }

                if (account instanceof SavingsAccount &&
                        newBalance.compareTo(
                                ((SavingsAccount) account).getMinimumBalance()) < 0) {

                    throw new IllegalStateException(
                            "Minimum balance requirement not satisfied.");
                }

                if (account instanceof CheckingAccount &&
                        newBalance.compareTo(
                                ((CheckingAccount) account).getOverdraftLimit().negate()) < 0) {

                    throw new IllegalStateException(
                            "Overdraft limit exceeded after fee.");
                }

                if (!accountDAO.updateBalance(
                        connection, account.getAccountId(), newBalance)) {
                    throw new SQLException("Withdrawal balance update failed.");
                }

                saveTransaction(connection, account, null,
                        "WITHDRAWAL", amount, newBalance, "Cash withdrawal");

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public void transfer(String senderNumber, String receiverNumber,
                         BigDecimal amount) throws SQLException {

        validateAmount(amount);

        if (senderNumber.equals(receiverNumber)) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                BankAccount sender;
                BankAccount receiver;

                if (senderNumber.compareTo(receiverNumber) < 0) {

                    sender = accountDAO.getAccountByNumber(connection, senderNumber);
                    receiver = accountDAO.getAccountByNumber(connection, receiverNumber);

                } else {

                    receiver = accountDAO.getAccountByNumber(connection, receiverNumber);
                    sender = accountDAO.getAccountByNumber(connection, senderNumber);
                }

                validateActiveAccount(sender);
                validateActiveAccount(receiver);

                BigDecimal senderNewBalance =
                        sender.getBalance().subtract(amount);

                if (sender instanceof SavingsAccount) {

                    if (senderNewBalance.compareTo(
                            ((SavingsAccount) sender).getMinimumBalance()) < 0) {
                        throw new IllegalStateException(
                                "Insufficient savings balance.");
                    }

                } else if (sender instanceof CheckingAccount) {

                    BigDecimal limit =
                            ((CheckingAccount) sender).getOverdraftLimit();

                    if (senderNewBalance.compareTo(limit.negate()) < 0) {
                        throw new IllegalStateException(
                                "Overdraft limit exceeded.");
                    }

                    if (senderNewBalance.compareTo(BigDecimal.ZERO) < 0) {
                        senderNewBalance =
                                senderNewBalance.subtract(OVERDRAFT_FEE);
                    }

                    if (senderNewBalance.compareTo(limit.negate()) < 0) {
                        throw new IllegalStateException(
                                "Overdraft fee exceeds available limit.");
                    }
                }

                BigDecimal receiverNewBalance =
                        receiver.getBalance().add(amount);

                if (!accountDAO.updateBalance(
                        connection, sender.getAccountId(), senderNewBalance)) {
                    throw new SQLException("Sender balance update failed.");
                }

                if (!accountDAO.updateBalance(
                        connection, receiver.getAccountId(), receiverNewBalance)) {
                    throw new SQLException("Receiver balance update failed.");
                }

                saveTransaction(connection, sender, receiver.getAccountId(),
                        "TRANSFER_OUT", amount, senderNewBalance,
                        "Transfer to " + receiverNumber);

                saveTransaction(connection, receiver, sender.getAccountId(),
                        "TRANSFER_IN", amount, receiverNewBalance,
                        "Transfer from " + senderNumber);

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }
    }

    private void validateActiveAccount(BankAccount account) {

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalStateException("Account is not active.");
        }
    }

    private void saveTransaction(Connection connection,
                                 BankAccount account,
                                 Integer relatedAccountId,
                                 String type,
                                 BigDecimal amount,
                                 BigDecimal balance,
                                 String description) throws SQLException {

        Transaction transaction = new Transaction(
                0,
                account.getAccountId(),
                relatedAccountId,
                type,
                amount,
                balance,
                description,
                LocalDateTime.now()
        );

        if (!transactionDAO.addTransaction(connection, transaction)) {
            throw new SQLException("Transaction could not be saved.");
        }
    }
}
