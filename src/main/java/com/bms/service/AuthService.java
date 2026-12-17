
package com.bms.service;

import com.bms.dao.UserDAO;
import com.bms.model.User;
import com.bms.util.PasswordUtil;

import java.sql.SQLException;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank() ||
                password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Username and password are required.");
        }

        User user = userDAO.getUserByUsername(username);

        if (user == null) {
            return null;
        }

        boolean valid = PasswordUtil.verifyPassword(
                password, user.getPasswordHash());

        return valid ? user : null;
    }

    public String hashPassword(String password) {

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Password cannot be empty.");
        }

        return PasswordUtil.hashPassword(password);
    }

    public boolean changePassword(
            int userId,
            String currentPassword,
            String newPassword) throws SQLException {

        if (currentPassword == null || currentPassword.isBlank() ||
                newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "All password fields are required.");
        }

        User user = userDAO.getUserByUsername(
                getUsernameById(userId));

        if (user == null ||
                !PasswordUtil.verifyPassword(
                        currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Current password is incorrect.");
        }

        if (newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "New password must be at least 8 characters.");
        }

        String newHash = PasswordUtil.hashPassword(newPassword);

        return userDAO.updatePassword(userId, newHash);
    }

    private String getUsernameById(int userId) throws SQLException {
        return userDAO.getUsernameById(userId);
    }
}
