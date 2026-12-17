package com.bms.dao;

import com.bms.DatabaseConnection;
import com.bms.model.Customer;
import com.bms.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public boolean addUser(User user) throws SQLException {

        String sql = "INSERT INTO users " +
                "(customer_id, username, password_hash, role) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (user.getCustomer() == null) {
                statement.setNull(1, java.sql.Types.INTEGER);
            } else {
                statement.setInt(1, user.getCustomer().getCustomerId());
            }

            statement.setString(2, user.getUsername());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole());

            return statement.executeUpdate() > 0;
        }
    }

    public User getUserByUsername(String username) throws SQLException {

        String sql = "SELECT u.*, c.full_name, c.email, c.phone, c.address " +
                "FROM users u " +
                "LEFT JOIN customers c ON u.customer_id = c.customer_id " +
                "WHERE u.username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Customer customer = null;

                    int customerId = result.getInt("customer_id");

                    if (!result.wasNull()) {
                        customer = new Customer(
                                customerId,
                                result.getString("full_name"),
                                result.getString("email"),
                                result.getString("phone"),
                                result.getString("address")
                        );
                    }

                    return new User(
                            result.getInt("user_id"),
                            customer,
                            result.getString("username"),
                            result.getString("password_hash"),
                            result.getString("role")
                    );
                }
            }
        }

        return null;
    }

    public boolean usernameExists(String username) throws SQLException {

        String sql = "SELECT user_id FROM users WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean updatePassword(int userId, String newPasswordHash)
            throws SQLException {

        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newPasswordHash);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public String getUsernameById(int userId) throws SQLException {

        String sql = "SELECT username FROM users WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getString("username");
                }
            }
        }

        return null;
    }
}
