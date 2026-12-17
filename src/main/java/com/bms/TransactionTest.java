package com.bms;

import com.bms.service.TransactionService;
import com.bms.dao.AccountDAO;
import com.bms.model.BankAccount;

import java.math.BigDecimal;

public class TransactionTest {

    public static void main(String[] args) throws Exception {

        TransactionService transactionService = new TransactionService();
        AccountDAO accountDAO = new AccountDAO();

        String senderNumber = "BMSDBC5E333DED8";
        String receiverNumber = "BMSDEA7BD68964C";

        BankAccount senderBefore =
                accountDAO.getAccountByNumber(senderNumber);

        BankAccount receiverBefore =
                accountDAO.getAccountByNumber(receiverNumber);

        if (senderBefore == null || receiverBefore == null) {
            System.out.println("One or both accounts not found!");
            return;
        }

        System.out.println("Sender balance before: "
                + senderBefore.getBalance());

        System.out.println("Receiver balance before: "
                + receiverBefore.getBalance());

        transactionService.transfer(
                senderNumber,
                receiverNumber,
                new BigDecimal("500.00")
        );

        BankAccount senderAfter =
                accountDAO.getAccountByNumber(senderNumber);

        BankAccount receiverAfter =
                accountDAO.getAccountByNumber(receiverNumber);

        System.out.println("\nTransfer successful!");

        System.out.println("Sender balance after: "
                + senderAfter.getBalance());

        System.out.println("Receiver balance after: "
                + receiverAfter.getBalance());
    }
}
