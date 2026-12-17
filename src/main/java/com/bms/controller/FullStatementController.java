
package com.bms.controller;

import com.bms.dao.AccountDAO;
import com.bms.dao.TransactionDAO;
import com.bms.model.BankAccount;
import com.bms.model.Transaction;
import com.bms.model.User;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class FullStatementController {

    @FXML private ComboBox<BankAccount> accountComboBox;

    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;

    @FXML private TableView<Transaction> transactionTable;

    @FXML private TableColumn<Transaction, LocalDateTime> dateColumn;
    @FXML private TableColumn<Transaction, String> typeColumn;
    @FXML private TableColumn<Transaction, BigDecimal> amountColumn;
    @FXML private TableColumn<Transaction, BigDecimal> balanceColumn;

    @FXML private Label messageLabel;

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionDate")
        );

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionType")
        );

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount")
        );

        balanceColumn.setCellValueFactory(
                new PropertyValueFactory<>("resultingBalance")
        );

        accountComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(BankAccount account) {
                if (account == null) return "";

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
            List<BankAccount> accounts = accountDAO.getAccountsByCustomer(
                    currentUser.getCustomer().getCustomerId()
            );

            accountComboBox.getItems().setAll(accounts);

        } catch (SQLException e) {
            showError("Unable to load accounts.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewStatement() {

        BankAccount selectedAccount = accountComboBox.getValue();

        if (selectedAccount == null) {
            showError("Please select an account.");
            return;
        }

        if (startDatePicker.getValue() == null
                || endDatePicker.getValue() == null) {
            showError("Please select both start and end dates.");
            return;
        }

        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            showError("End date cannot be before start date.");
            return;
        }

        try {
            Timestamp startDate = Timestamp.valueOf(
                    startDatePicker.getValue().atStartOfDay()
            );

            Timestamp endDate = Timestamp.valueOf(
                    endDatePicker.getValue().atTime(LocalTime.MAX)
            );

            List<Transaction> transactions =
                    transactionDAO.getTransactionsByDate(
                            selectedAccount.getAccountId(),
                            startDate,
                            endDate
                    );

            transactionTable.setItems(
                    FXCollections.observableArrayList(transactions)
            );

            messageLabel.setStyle("-fx-text-fill: green;");

            messageLabel.setText(
                    transactions.isEmpty()
                            ? "No transactions found for this date range."
                            : "Showing " + transactions.size()
                            + " transactions."
            );

        } catch (SQLException e) {
            showError("Unable to load the account statement.");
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
