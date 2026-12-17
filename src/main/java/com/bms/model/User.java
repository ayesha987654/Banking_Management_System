package com.bms.model;

public class User {

    private int userId;
    private Customer customer;
    private String username;
    private String passwordHash;
    private String role;

    public User(int userId, Customer customer, String username,
                String passwordHash, String role) {

        this.userId = userId;
        this.customer = customer;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }
}
