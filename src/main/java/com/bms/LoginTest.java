
package com.bms;

import com.bms.model.User;
import com.bms.service.AuthService;

public class LoginTest {

    public static void main(String[] args) {

        AuthService authService = new AuthService();

        try {
            System.out.println("===== CUSTOMER LOGIN TEST =====");

            User user = authService.login("customer1", "Customer123!");

            if (user != null) {
                System.out.println("Customer login successful!");
                System.out.println("Username: " + user.getUsername());
                System.out.println("Role: " + user.getRole());
            } else {
                System.out.println("Customer login failed!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
