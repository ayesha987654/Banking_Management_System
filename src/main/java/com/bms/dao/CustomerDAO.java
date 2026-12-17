
package com.bms.dao;

import com.bms.DatabaseConnection;
import com.bms.model.Customer;
import com.bms.util.PasswordUtil;
import java.sql.Statement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public boolean addCustomer(Customer customer) throws SQLException {

        String sql = "INSERT INTO customers " +
                "(full_name, email, phone, address) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getFullName());
            statement.setString(2, customer.getEmail());
            statement.setString(3, customer.getPhone());
            statement.setString(4, customer.getAddress());

            return statement.executeUpdate() > 0;
        }
    }



    public boolean addCustomerWithLogin(
            Customer customer,
            String username,
            String passwordHash) throws SQLException {

        String customerSql = "INSERT INTO customers " +
                "(full_name, email, phone, address) VALUES (?, ?, ?, ?)";

        String userSql = "INSERT INTO users " +
                "(customer_id, username, password_hash, role) " +
                "VALUES (?, ?, ?, 'CUSTOMER')";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int customerId;

                try (PreparedStatement customerStatement =
                             connection.prepareStatement(
                                     customerSql,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    customerStatement.setString(1, customer.getFullName());
                    customerStatement.setString(2, customer.getEmail());
                    customerStatement.setString(3, customer.getPhone());
                    customerStatement.setString(4, customer.getAddress());

                    customerStatement.executeUpdate();

                    try (ResultSet keys =
                                 customerStatement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Unable to retrieve customer ID.");
                        }

                        customerId = keys.getInt(1);
                    }
                }

                try (PreparedStatement userStatement =
                             connection.prepareStatement(userSql)) {

                    userStatement.setInt(1, customerId);
                    userStatement.setString(2, username);
                    userStatement.setString(3, passwordHash);

                    userStatement.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }


    public Customer getCustomerById(int customerId) throws SQLException {

        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return new Customer(
                            result.getInt("customer_id"),
                            result.getString("full_name"),
                            result.getString("email"),
                            result.getString("phone"),
                            result.getString("address")
                    );
                }
            }
        }

        return null;
    }

    public Customer getCustomerById(Connection connection, int customerId)
            throws SQLException {

        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return new Customer(
                            result.getInt("customer_id"),
                            result.getString("full_name"),
                            result.getString("email"),
                            result.getString("phone"),
                            result.getString("address")
                    );
                }
            }
        }

        return null;
    }

    public boolean updateCustomer(Customer customer) throws SQLException {

        String sql = "UPDATE customers SET full_name = ?, " +
                "email = ?, phone = ?, address = ? WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getFullName());
            statement.setString(2, customer.getEmail());
            statement.setString(3, customer.getPhone());
            statement.setString(4, customer.getAddress());
            statement.setInt(5, customer.getCustomerId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteCustomer(int customerId) throws SQLException {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            return statement.executeUpdate() > 0;
        }
    }

    public List<Customer> getAllCustomers() throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = "SELECT * FROM customers ORDER BY customer_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Customer customer = new Customer(
                        result.getInt("customer_id"),
                        result.getString("full_name"),
                        result.getString("email"),
                        result.getString("phone"),
                        result.getString("address")
                );

                customers.add(customer);
            }
        }

        return customers;
    }
}
