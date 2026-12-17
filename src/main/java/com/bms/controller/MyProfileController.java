package com.bms.controller;

import com.bms.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class MyProfileController {

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label addressLabel;

    @FXML
    private Label usernameLabel;

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;

        if (user.getCustomer() != null) {
            nameLabel.setText("Name: " + user.getCustomer().getFullName());
            emailLabel.setText("Email: " + user.getCustomer().getEmail());
            phoneLabel.setText("Phone: " + user.getCustomer().getPhone());
            addressLabel.setText("Address: " + user.getCustomer().getAddress());
        }

        usernameLabel.setText("Username: " + user.getUsername());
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

            Stage stage = (Stage) nameLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 700));
            stage.setTitle("Customer Dashboard");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}