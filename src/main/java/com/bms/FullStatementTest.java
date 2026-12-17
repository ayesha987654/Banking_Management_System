
package com.bms;

import com.bms.dao.TransactionDAO;
import com.bms.model.Transaction;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

public class FullStatementTest {

    public static void main(String[] args) throws Exception {

        TransactionDAO transactionDAO = new TransactionDAO();

        int accountId = 1;

        // Test date range: December 16, 2026
        Timestamp startDate = Timestamp.valueOf(
                LocalDateTime.of(2026, 12, 16, 0, 0));

        Timestamp endDate = Timestamp.valueOf(
                LocalDateTime.of(2026, 12, 16, 23, 59, 59));

        List<Transaction> transactions =
                transactionDAO.getTransactionsByDate(
                        accountId, startDate, endDate);

        System.out.println("===== FULL ACCOUNT STATEMENT =====");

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

        System.out.println("\nTotal transactions: "
                + transactions.size());
    }
}
