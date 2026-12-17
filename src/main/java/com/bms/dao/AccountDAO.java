package com.bms.dao;

import com.bms.DatabaseConnection;
import com.bms.model.*;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public boolean addAccount(BankAccount account) throws SQLException {

        String sql = "INSERT INTO accounts " +
                "(account_number, customer_id, account_type, balance, status, " +
                "minimum_balance, overdraft_limit) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, account.getAccountNumber());
            statement.setInt(2, account.getCustomer().getCustomerId());
            statement.setString(3, account.getAccountType());
            statement.setBigDecimal(4, account.getBalance());
            statement.setString(5, account.getStatus());

            if (account instanceof SavingsAccount) {
                statement.setBigDecimal(6,
                        ((SavingsAccount) account).getMinimumBalance());
                statement.setBigDecimal(7, BigDecimal.ZERO);

            } else if (account instanceof CheckingAccount) {
                statement.setBigDecimal(6, BigDecimal.ZERO);
                statement.setBigDecimal(7,
                        ((CheckingAccount) account).getOverdraftLimit());
            }

            return statement.executeUpdate() > 0;
        }
    }

    public BankAccount getAccountByNumber(String accountNumber)
            throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    CustomerDAO customerDAO = new CustomerDAO();

                    int customerId = result.getInt("customer_id");

                    Customer customer =
                            customerDAO.getCustomerById(customerId);

                    String type = result.getString("account_type");

                    if (type.equals("SAVINGS")) {
                        return new SavingsAccount(
                                result.getInt("account_id"),
                                result.getString("account_number"),
                                customer,
                                result.getBigDecimal("balance"),
                                result.getString("status"),
                                result.getBigDecimal("minimum_balance")
                        );
                    }

                    if (type.equals("CHECKING")) {
                        return new CheckingAccount(
                                result.getInt("account_id"),
                                result.getString("account_number"),
                                customer,
                                result.getBigDecimal("balance"),
                                result.getString("status"),
                                result.getBigDecimal("overdraft_limit")
                        );
                    }
                }
            }
        }

        return null;
    }

    public List<BankAccount> getAccountsByCustomer(int customerId)
            throws SQLException {

        List<BankAccount> accounts = new ArrayList<>();

        String sql = "SELECT * FROM accounts WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                CustomerDAO customerDAO = new CustomerDAO();

                Customer customer = customerDAO.getCustomerById(customerId);

                while (result.next()) {

                    String type = result.getString("account_type");

                    if ("SAVINGS".equals(type)) {

                        accounts.add(new SavingsAccount(
                                result.getInt("account_id"),
                                result.getString("account_number"),
                                customer,
                                result.getBigDecimal("balance"),
                                result.getString("status"),
                                result.getBigDecimal("minimum_balance")
                        ));

                    } else if ("CHECKING".equals(type)) {

                        accounts.add(new CheckingAccount(
                                result.getInt("account_id"),
                                result.getString("account_number"),
                                customer,
                                result.getBigDecimal("balance"),
                                result.getString("status"),
                                result.getBigDecimal("overdraft_limit")
                        ));
                    }
                }
            }
        }

        return accounts;
    }
    public boolean updateBalance(int accountId, BigDecimal balance)
            throws SQLException {

        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, balance);
            statement.setInt(2, accountId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int accountId, String status)
            throws SQLException {

        String sql = "UPDATE accounts SET status = ? WHERE account_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, accountId);

            return statement.executeUpdate() > 0;
        }
    }


    public BankAccount getAccountByNumber(Connection connection,
                                          String accountNumber)
            throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_number = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    int customerId = result.getInt("customer_id");

                    CustomerDAO customerDAO = new CustomerDAO();
                    Customer customer = customerDAO.getCustomerById(connection, customerId);

                    String type = result.getString("account_type");

                    if ("SAVINGS".equals(type)) {
                        return new SavingsAccount(
                                result.getInt("account_id"),
                                result.getString("account_number"),
                                customer,
                                result.getBigDecimal("balance"),
                                result.getString("status"),
                                result.getBigDecimal("minimum_balance")
                        );
                    }

                    if ("CHECKING".equals(type)) {
                        return new CheckingAccount(
                                result.getInt("account_id"),
                                result.getString("account_number"),
                                customer,
                                result.getBigDecimal("balance"),
                                result.getString("status"),
                                result.getBigDecimal("overdraft_limit")
                        );
                    }
                }
            }
        }

        return null;
    }

    public boolean updateBalance(Connection connection, int accountId,
                                 BigDecimal balance) throws SQLException {

        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, balance);
            statement.setInt(2, accountId);

            return statement.executeUpdate() > 0;
        }
    }


    public BankAccount getAccountById(int accountId) throws SQLException {

        String sql = "SELECT account_number FROM accounts WHERE account_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    String accountNumber = result.getString("account_number");
                    return getAccountByNumber(accountNumber);
                }
            }
        }

        return null;
    }


}
