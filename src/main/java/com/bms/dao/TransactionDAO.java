
package com.bms.dao;

import com.bms.DatabaseConnection;
import com.bms.model.Transaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public boolean addTransaction(Transaction transaction)
            throws SQLException {

        String sql = "INSERT INTO transactions " +
                "(account_id, related_account_id, transaction_type, " +
                "amount, resulting_balance, description, transaction_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, transaction.getAccountId());

            if (transaction.getRelatedAccountId() == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, transaction.getRelatedAccountId());
            }

            statement.setString(3, transaction.getTransactionType());
            statement.setBigDecimal(4, transaction.getAmount());
            statement.setBigDecimal(5, transaction.getResultingBalance());
            statement.setString(6, transaction.getDescription());

            statement.setTimestamp(7,
                    Timestamp.valueOf(transaction.getTransactionDate()));

            return statement.executeUpdate() > 0;
        }
    }

    public boolean addTransaction(Connection connection,
                                  Transaction transaction)
            throws SQLException {

        String sql = "INSERT INTO transactions " +
                "(account_id, related_account_id, transaction_type, " +
                "amount, resulting_balance, description, transaction_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, transaction.getAccountId());

            if (transaction.getRelatedAccountId() == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, transaction.getRelatedAccountId());
            }

            statement.setString(3, transaction.getTransactionType());
            statement.setBigDecimal(4, transaction.getAmount());
            statement.setBigDecimal(5, transaction.getResultingBalance());
            statement.setString(6, transaction.getDescription());

            statement.setTimestamp(7,
                    Timestamp.valueOf(transaction.getTransactionDate()));

            return statement.executeUpdate() > 0;
        }
    }

    public List<Transaction> getTransactionHistory(int accountId)
            throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions " +
                "WHERE account_id = ? ORDER BY transaction_date DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    transactions.add(mapTransaction(result));
                }
            }
        }

        return transactions;
    }

    public List<Transaction> getMiniStatement(int accountId)
            throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions " +
                "WHERE account_id = ? " +
                "ORDER BY transaction_date DESC, transaction_id DESC LIMIT 5";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    transactions.add(mapTransaction(result));
                }
            }
        }

        return transactions;
    }

    public List<Transaction> getTransactionsByDate(
            int accountId, Timestamp startDate, Timestamp endDate)
            throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions " +
                "WHERE account_id = ? AND transaction_date BETWEEN ? AND ? " +
                "ORDER BY transaction_date DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);
            statement.setTimestamp(2, startDate);
            statement.setTimestamp(3, endDate);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    transactions.add(mapTransaction(result));
                }
            }
        }

        return transactions;
    }

    public List<Transaction> getAllTransactions() throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions " +
                "ORDER BY transaction_date DESC, transaction_id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                transactions.add(mapTransaction(result));
            }
        }

        return transactions;
    }

    private Transaction mapTransaction(ResultSet result)
            throws SQLException {

        Timestamp timestamp = result.getTimestamp("transaction_date");

        return new Transaction(
                result.getLong("transaction_id"),
                result.getInt("account_id"),
                (Integer) result.getObject("related_account_id"),
                result.getString("transaction_type"),
                result.getBigDecimal("amount"),
                result.getBigDecimal("resulting_balance"),
                result.getString("description"),
                timestamp.toLocalDateTime()
        );
    }
}
