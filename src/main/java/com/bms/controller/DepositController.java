package com.bms.controller;

import com.bms.dao.AccountDAO;
import com.bms.model.BankAccount;
import com.bms.model.User;
import com.bms.service.TransactionService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class DepositController {

    @FXML
    private ComboBox<BankAccount> accountComboBox;

    @FXML
    private TextField amountField;

    @FXML
    private Label messageLabel;

    @FXML
    private Button backButton;

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionService transactionService =
            new TransactionService();

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;

        accountComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(BankAccount account) {
                if (account == null) {
                    return "";
                }

                return account.getAccountNumber()
                        + " (" + account.getAccountType() + ")";
            }

            @Override
            public BankAccount fromString(String string) {
                return null;
            }
        });

        loadAccounts();
    }

    private void loadAccounts() {
        try {
            List<BankAccount> accounts =
                    accountDAO.getAccountsByCustomer(
                            currentUser.getCustomer().getCustomerId()
                    );

            accountComboBox.getItems().clear();
            accountComboBox.getItems().addAll(accounts);

        } catch (SQLException e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Unable to load accounts.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeposit() {

        BankAccount selectedAccount =
                accountComboBox.getValue();

        if (selectedAccount == null) {
            showError("Please select an account.");
            return;
        }

        try {
            BigDecimal amount =
                    new BigDecimal(amountField.getText().trim());

            transactionService.deposit(
                    selectedAccount.getAccountNumber(),
                    amount
            );

            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText(
                    "Deposit successful! PKR " + amount.toPlainString()
                            + " deposited."
            );

            amountField.clear();
            loadAccounts();

        } catch (NumberFormatException e) {
            showError("Please enter a valid amount.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            showError(e.getMessage());

        } catch (SQLException e) {
            showError("Database error. Deposit could not be completed.");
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

            CustomerDashboardController controller =
                    loader.getController();

            controller.setUser(currentUser);

            Stage stage = (Stage) backButton.getScene().getWindow();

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
