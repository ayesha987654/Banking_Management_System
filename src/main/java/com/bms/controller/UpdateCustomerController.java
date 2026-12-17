
package com.bms.controller;

import com.bms.dao.CustomerDAO;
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

public class UpdateCustomerController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private Label messageLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();

    private Customer selectedCustomer;
    private User currentUser;

    public void setCustomer(Customer customer) {
        this.selectedCustomer = customer;

        nameField.setText(customer.getFullName());
        emailField.setText(customer.getEmail());
        phoneField.setText(customer.getPhone());
        addressField.setText(customer.getAddress());
    }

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
            messageLabel.setText("Please fill in all fields.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            messageLabel.setText("Please enter a valid email.");
            return;
        }

        selectedCustomer.setFullName(name);
        selectedCustomer.setEmail(email);
        selectedCustomer.setPhone(phone);
        selectedCustomer.setAddress(address);

        try {
            if (customerDAO.updateCustomer(selectedCustomer)) {
                messageLabel.setStyle("-fx-text-fill: green;");
                messageLabel.setText("Customer updated successfully!");
            } else {
                messageLabel.setText("Unable to update customer.");
            }

        } catch (SQLException e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Database error. Unable to update customer.");
            e.printStackTrace();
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
