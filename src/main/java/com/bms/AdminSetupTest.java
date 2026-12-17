package com.bms;

import com.bms.dao.UserDAO;
import com.bms.model.User;
import com.bms.service.AuthService;

public class AdminSetupTest {

    public static void main(String[] args) throws Exception {

        AuthService authService = new AuthService();
        UserDAO userDAO = new UserDAO();

        String username = "admin";

        // Choose your own password
        String password = "Admin123!";

        if (userDAO.usernameExists(username)) {
            System.out.println("Admin username already exists.");
            return;
        }

        String hashedPassword =
                authService.hashPassword(password);

        User admin = new User(
                0,
                null,
                username,
                hashedPassword,
                "ADMIN"
        );

        boolean created = userDAO.addUser(admin);

        if (created) {
            System.out.println("Admin account created successfully!");
            System.out.println("Username: " + username);
            System.out.println("Password was securely hashed.");
        } else {
            System.out.println("Admin account creation failed.");
        }
    }
}
