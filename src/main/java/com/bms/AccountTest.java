
package com.bms;

import com.bms.dao.AccountDAO;
import com.bms.dao.CustomerDAO;
import com.bms.model.Customer;
import com.bms.model.CheckingAccount;
import com.bms.model.BankAccount;
import com.bms.util.AccountNumberGenerator;
import com.bms.service.AccountService;

import java.math.BigDecimal;

public class AccountTest {

    public static void main(String[] args) throws java.sql.SQLException {

        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();
        AccountService accountService = new AccountService();

        Customer customer = customerDAO.getCustomerById(3);

        if (customer == null) {
            System.out.println("Customer not found!");
            return;
        }

        String accountNumber = AccountNumberGenerator.generateAccountNumber();

        CheckingAccount account = new CheckingAccount(
                0,
                accountNumber,
                customer,
                new BigDecimal("10000.00"),
                "ACTIVE",
                new BigDecimal("3000.00")
        );

        boolean added = accountDAO.addAccount(account);

        if (!added) {
            System.out.println("Account creation failed.");
            return;
        }

        System.out.println("Checking account created successfully!");
        System.out.println("Account Number: " + accountNumber);

        BankAccount retrieved = accountDAO.getAccountByNumber(accountNumber);

        if (retrieved != null) {
            System.out.println("Account retrieved successfully!");
            System.out.println("Account Type: " + retrieved.getAccountType());
            System.out.println("Balance: " + retrieved.getBalance());
        }

        // Test account status management
        System.out.println("\nTesting account status:");

        int accountId = retrieved.getAccountId();

        boolean frozen = accountService.freezeAccount(accountId);
        System.out.println("Freeze result: " + frozen);

        boolean activated = accountService.activateAccount(accountId);
        System.out.println("Activate result: " + activated);

        boolean closed = accountService.closeAccount(accountId);
        System.out.println("Close result: " + closed);

        try {
            accountService.activateAccount(accountId);
            System.out.println("ERROR: Closed account was activated!");
        } catch (IllegalStateException e) {
            System.out.println("Closed account protection: " + e.getMessage());
        }

        try {
            accountService.freezeAccount(accountId);
            System.out.println("ERROR: Closed account was frozen!");
        } catch (IllegalStateException e) {
            System.out.println("Closed account freeze protection: " + e.getMessage());
        }

        try {
            accountService.freezeAccount(9999);
            System.out.println("ERROR: Invalid account was accepted!");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid account protection: " + e.getMessage());
        }
    }
}
