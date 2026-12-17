package com.bms;

import com.bms.dao.CustomerDAO;
import com.bms.model.Customer;

public class CustomerTest {

    public static void main(String[] args) throws java.sql.SQLException {

        CustomerDAO customerDAO = new CustomerDAO();

        Customer customer = new Customer(
                0,
                "Bank Test Customer",
                "banktest@gmail.com",
                "03001112222",
                "Lahore"
        );

        boolean added = customerDAO.addCustomer(customer);

        if (added) {
            System.out.println("Test customer created successfully!");
        } else {
            System.out.println("Customer creation failed.");
        }
    }
}