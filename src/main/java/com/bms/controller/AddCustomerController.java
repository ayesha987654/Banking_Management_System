package com.bms.controller;

import com.bms.service.CustomerService;
import com.bms.model.Customer;
import com.bms.model.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class AddCustomerController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private Label messageLabel;

    private final CustomerService customerService = new CustomerService();

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;
    }


    @FXML
    private void handleSave() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();

        if (name.isEmpty() || email.isEmpty()
                || phone.isEmpty() || address.isEmpty()) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Please fill in all fields.");
            return;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Please enter a valid email.");
            return;
        }

        try {
            Customer customer = new Customer(
                    0, name, email, phone, address
            );

            String temporaryPassword =
                    customerService.addCustomerWithLogin(customer);

            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText(
                    "Customer and login created successfully!\n" +
                            "Username: " + email + "\n" +
                            "Temporary Password: " + temporaryPassword
            );

            nameField.clear();
            emailField.clear();
            phoneField.clear();
            addressField.clear();

        } catch (IllegalArgumentException e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText(e.getMessage());

        } catch (SQLException e) {
            messageLabel.setStyle("-fx-text-fill: red;");

            if (e.getMessage() != null &&
                    (e.getMessage().contains("Duplicate") ||
                            e.getMessage().contains("unique"))) {
                messageLabel.setText(
                        "This email or username is already registered."
                );
            } else {
                messageLabel.setText(
                        "Database error. Unable to create customer login."
                );
                e.printStackTrace();
            }
        }
    }


    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/ManageCustomers.fxml")
            );

            Parent root = loader.load();

            ManageCustomersController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) messageLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 650));
            stage.setTitle("Manage Customers");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
