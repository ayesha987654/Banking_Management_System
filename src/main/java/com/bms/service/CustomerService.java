package com.bms.service;

import com.bms.dao.CustomerDAO;
import com.bms.model.Customer;

import java.security.SecureRandom;

import java.sql.SQLException;

public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();



    private final AuthService authService = new AuthService();

    private static final java.security.SecureRandom RANDOM =
            new java.security.SecureRandom();

    private static final String PASSWORD_CHARS =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#$";

    public String addCustomerWithLogin(Customer customer)
            throws SQLException {

        validateCustomer(customer);

        String username = customer.getEmail();

        if (username.length() > 50) {
            throw new IllegalArgumentException(
                    "Email must not exceed 50 characters.");
        }

        StringBuilder password = new StringBuilder();

        for (int i = 0; i < 12; i++) {
            password.append(
                    PASSWORD_CHARS.charAt(
                            RANDOM.nextInt(PASSWORD_CHARS.length())
                    )
            );
        }

        String temporaryPassword = password.toString();

        String passwordHash =
                authService.hashPassword(temporaryPassword);

        System.out.println("Generated password: " + temporaryPassword);
        System.out.println("Password verification test: " +
                com.bms.util.PasswordUtil.verifyPassword(
                        temporaryPassword, passwordHash));

        boolean saved = customerDAO.addCustomerWithLogin(
                customer,
                username,
                passwordHash
        );

        if (!saved) {
            throw new SQLException("Unable to create customer login.");
        }

        return temporaryPassword;
    }


    public boolean addCustomer(Customer customer) throws SQLException {

        validateCustomer(customer);

        return customerDAO.addCustomer(customer);
    }

    public Customer getCustomer(int customerId) throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }

        return customerDAO.getCustomerById(customerId);
    }

    public boolean updateCustomer(Customer customer) throws SQLException {

        validateCustomer(customer);

        if (customer.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }

        return customerDAO.updateCustomer(customer);
    }

    public boolean deleteCustomer(int customerId) throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }

        return customerDAO.deleteCustomer(customerId);
    }

    private void validateCustomer(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be empty.");
        }

        if (customer.getFullName() == null ||
                customer.getFullName().isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }

        if (customer.getEmail() == null ||
                !customer.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }

        if (customer.getPhone() == null ||
                customer.getPhone().isBlank()) {
            throw new IllegalArgumentException("Phone number is required.");
        }
    }
}
