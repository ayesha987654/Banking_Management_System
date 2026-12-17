
package com.bms;

import com.bms.dao.TransactionDAO;
import com.bms.model.Transaction;

import java.util.List;

public class MiniStatementTest {

    public static void main(String[] args) throws Exception {

        TransactionDAO transactionDAO = new TransactionDAO();

        // Account ID 1 = Savings Account
        List<Transaction> transactions =
                transactionDAO.getMiniStatement(1);

        System.out.println("===== MINI STATEMENT =====");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction transaction : transactions) {

            System.out.println("\nTransaction ID: "
                    + transaction.getTransactionId());

            System.out.println("Type: "
                    + transaction.getTransactionType());

            System.out.println("Amount: PKR "
                    + transaction.getAmount());

            System.out.println("Balance: PKR "
                    + transaction.getResultingBalance());

            System.out.println("Description: "
                    + transaction.getDescription());

            System.out.println("Date: "
                    + transaction.getTransactionDate());

            System.out.println("--------------------------");
        }

        System.out.println("\nTotal transactions displayed: "
                + transactions.size());
    }
}
