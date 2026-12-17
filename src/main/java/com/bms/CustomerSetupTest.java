
package com.bms;

import com.bms.dao.UserDAO;
import com.bms.model.User;
import com.bms.service.AuthService;

public class CustomerSetupTest {

    public static void main(String[] args) {

        try {
            AuthService authService = new AuthService();
            UserDAO userDAO = new UserDAO();

            String password = "Customer123!";

            String hashedPassword = authService.hashPassword(password);

            User customerUser = new User(
                    0,
                    new com.bms.model.Customer(3, "Bank Test Customer",
                            "banktest@gmail.com", "03001112222", "Lahore"),
                    "customer1",
                    hashedPassword,
                    "CUSTOMER"
            );

            userDAO.addUser(customerUser);

            System.out.println("Customer login created successfully!");
            System.out.println("Username: customer1");
            System.out.println("Password: Customer123!");

        } catch (Exception e) {
            System.out.println("Error creating customer login:");
            e.printStackTrace();
        }
    }
}
