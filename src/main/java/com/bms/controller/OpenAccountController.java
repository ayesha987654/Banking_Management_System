
package com.bms.controller;

import com.bms.dao.CustomerDAO;
import com.bms.model.*;
import com.bms.service.AccountService;
import com.bms.util.AccountNumberGenerator;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class OpenAccountController {

    @FXML
    private ComboBox<Customer> customerComboBox;
    @FXML
    private Label customerLabel;
    @FXML
    private ComboBox<String> accountTypeComboBox;
    @FXML
    private TextField balanceField;
    @FXML
    private TextField minimumBalanceField;
    @FXML
    private TextField overdraftLimitField;
    @FXML
    private Label minimumBalanceLabel;
    @FXML
    private Label overdraftLimitLabel;
    @FXML
    private Label messageLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountService accountService = new AccountService();
    private com.bms.model.User currentUser;

    public void setUser(com.bms.model.User user) {
        this.currentUser = user;

        if ("CUSTOMER".equalsIgnoreCase(user.getRole())) {

            customerComboBox.setItems(
                    FXCollections.observableArrayList(user.getCustomer())
            );

            customerComboBox.setValue(user.getCustomer());

            customerComboBox.setVisible(false);
            customerComboBox.setManaged(false);

            customerLabel.setVisible(false);
            customerLabel.setManaged(false);
        }
    }

    @FXML
    public void initialize() {
        accountTypeComboBox.setItems(
                FXCollections.observableArrayList("SAVINGS", "CHECKING")
        );

        accountTypeComboBox.setOnAction(event -> {
            String selectedType = accountTypeComboBox.getValue();

            boolean isSavings = "SAVINGS".equals(selectedType);

            minimumBalanceField.setVisible(isSavings);
            minimumBalanceField.setManaged(isSavings);
            minimumBalanceLabel.setVisible(isSavings);
            minimumBalanceLabel.setManaged(isSavings);

            overdraftLimitField.setVisible(!isSavings);
            overdraftLimitField.setManaged(!isSavings);
            overdraftLimitLabel.setVisible(!isSavings);
            overdraftLimitLabel.setManaged(!isSavings);
        });

        customerComboBox.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);
                setText(empty || customer == null ? null :
                        customer.getCustomerId() + " - " + customer.getFullName());
            }
        });

        customerComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);
                setText(empty || customer == null ? null :
                        customer.getCustomerId() + " - " + customer.getFullName());
            }
        });

        loadCustomers();
    }

    private void loadCustomers() {
        try {
            List<Customer> customers = customerDAO.getAllCustomers();
            customerComboBox.setItems(
                    FXCollections.observableArrayList(customers)
            );
        } catch (SQLException e) {
            messageLabel.setText("Could not load customers.");
        }
    }

    @FXML
    private void handleOpenAccount() {
        try {
            Customer customer = customerComboBox.getValue();
            String type = accountTypeComboBox.getValue();

            if (customer == null || type == null) {
                throw new IllegalArgumentException(
                        "Please select a customer and account type.");
            }

            if (balanceField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter an opening balance.");
            }

            BigDecimal balance =
                    new BigDecimal(balanceField.getText().trim());

            if (balance.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Opening balance cannot be negative.");
            }

            String accountNumber =
                    AccountNumberGenerator.generateAccountNumber();

            BankAccount account;

            if ("SAVINGS".equals(type)) {
                String minimumText = minimumBalanceField.getText().trim();

                BigDecimal minimumBalance = minimumText.isEmpty()
                        ? BigDecimal.ZERO
                        : new BigDecimal(minimumText);

                if (minimumBalance.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException(
                            "Minimum balance cannot be negative.");
                }

                account = new SavingsAccount(
                        0, accountNumber, customer, balance,
                        "ACTIVE", minimumBalance);

            } else {
                String overdraftText = overdraftLimitField.getText().trim();

                BigDecimal overdraftLimit = overdraftText.isEmpty()
                        ? BigDecimal.ZERO
                        : new BigDecimal(overdraftText);


                if (overdraftLimit.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException(
                            "Overdraft limit cannot be negative.");
                }

                account = new CheckingAccount(
                        0, accountNumber, customer, balance,
                        "ACTIVE", overdraftLimit);
            }

            if (accountService.createAccount(account)) {
                messageLabel.setText(
                        "Account opened successfully!\nAccount Number: "
                                + accountNumber);

                balanceField.clear();
                minimumBalanceField.clear();
                overdraftLimitField.clear();
                if (!"CUSTOMER".equalsIgnoreCase(currentUser.getRole())) {
                    customerComboBox.getSelectionModel().clearSelection();
                }                accountTypeComboBox.getSelectionModel().clearSelection();
            } else {
                messageLabel.setText("Account could not be created.");
            }

        } catch (NumberFormatException e) {
            messageLabel.setText("Please enter valid numeric amounts.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            messageLabel.setText(e.getMessage());
        } catch (SQLException e) {
            messageLabel.setText("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        try {
            String dashboard;

            if ("CUSTOMER".equalsIgnoreCase(currentUser.getRole())) {
                dashboard = "/fxml/CustomerDashboard.fxml";
            } else {
                dashboard = "/fxml/AdminDashboard.fxml";
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(dashboard)
            );

            Parent root = loader.load();

            Stage stage = (Stage) messageLabel.getScene().getWindow();

            if ("CUSTOMER".equalsIgnoreCase(currentUser.getRole())) {
                CustomerDashboardController controller =
                        loader.getController();
                controller.setUser(currentUser);

                stage.setScene(new Scene(root, 1100, 700));
                stage.setTitle("Customer Dashboard");

            } else {
                AdminDashboardController controller =
                        loader.getController();
                controller.setUser(currentUser);

                stage.setScene(new Scene(root, 1100, 700));
                stage.setTitle("Admin Dashboard");
            }

            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}