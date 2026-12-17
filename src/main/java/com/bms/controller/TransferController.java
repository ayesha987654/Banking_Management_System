
package com.bms.controller;

import com.bms.dao.AccountDAO;
import com.bms.model.BankAccount;
import com.bms.model.User;
import com.bms.service.TransactionService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class TransferController {

    @FXML private ComboBox<BankAccount> fromAccountComboBox;
    @FXML private ComboBox<BankAccount> toAccountComboBox;
    @FXML private TextField amountField;
    @FXML private Label messageLabel;

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionService transactionService = new TransactionService();

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;

        StringConverter<BankAccount> converter = new StringConverter<>() {
            @Override
            public String toString(BankAccount account) {
                if (account == null) return "";
                return account.getAccountNumber() + " (" + account.getAccountType() + ")";
            }

            @Override
            public BankAccount fromString(String string) {
                return null;
            }
        };

        fromAccountComboBox.setConverter(converter);
        toAccountComboBox.setConverter(converter);

        loadAccounts();
    }

    private void loadAccounts() {
        try {
            List<BankAccount> accounts = accountDAO.getAccountsByCustomer(
                    currentUser.getCustomer().getCustomerId()
            );

            fromAccountComboBox.getItems().setAll(accounts);
            toAccountComboBox.getItems().setAll(accounts);

        } catch (SQLException e) {
            showError("Unable to load accounts.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleTransfer() {
        BankAccount fromAccount = fromAccountComboBox.getValue();
        BankAccount toAccount = toAccountComboBox.getValue();

        if (fromAccount == null || toAccount == null) {
            showError("Please select both accounts.");
            return;
        }

        if (fromAccount.getAccountNumber().equals(toAccount.getAccountNumber())) {
            showError("Source and destination accounts must be different.");
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountField.getText().trim());

            transactionService.transfer(
                    fromAccount.getAccountNumber(),
                    toAccount.getAccountNumber(),
                    amount
            );

            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText(
                    "Transfer successful! PKR " + amount.toPlainString() + " transferred."
            );

            amountField.clear();
            loadAccounts();

        } catch (NumberFormatException e) {
            showError("Please enter a valid amount.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Database error. Transfer could not be completed.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/CustomerDashboard.fxml")
            );

            Parent root = loader.load();

            CustomerDashboardController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) messageLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 700));
            stage.setTitle("Customer Dashboard");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Unable to return to dashboard.");
        }
    }

    private void showError(String message) {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(message);
    }
}
