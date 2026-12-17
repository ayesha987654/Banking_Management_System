
package com.bms.controller;

import com.bms.model.User;
import com.bms.service.AuthService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class ChangePasswordController {

    @FXML
    private PasswordField currentPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label messageLabel;

    private User currentUser;
    private boolean adminMode = false;

    private final AuthService authService = new AuthService();

    public void setUser(User user) {
        this.currentUser = user;
    }

    public void setAdminMode(boolean adminMode) {
        this.adminMode = adminMode;
    }

    @FXML
    private void handleChangePassword() {

        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (currentPassword.isBlank() ||
                newPassword.isBlank() ||
                confirmPassword.isBlank()) {
            messageLabel.setText("Please fill in all fields.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            messageLabel.setText("New passwords do not match.");
            return;
        }

        try {
            boolean updated = authService.changePassword(
                    currentUser.getUserId(),
                    currentPassword,
                    newPassword
            );

            if (updated) {
                messageLabel.setText("Password changed successfully!");
                currentPasswordField.clear();
                newPasswordField.clear();
                confirmPasswordField.clear();
            } else {
                messageLabel.setText("Password could not be updated.");
            }

        } catch (IllegalArgumentException e) {
            messageLabel.setText(e.getMessage());

        } catch (SQLException e) {
            messageLabel.setText("Database error. Please try again.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        try {
            String fxml = adminMode
                    ? "/fxml/AdminDashboard.fxml"
                    : "/fxml/CustomerDashboard.fxml";

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxml)
            );

            Parent root = loader.load();

            if (adminMode) {
                AdminDashboardController controller = loader.getController();
                controller.setUser(currentUser);
            } else {
                CustomerDashboardController controller = loader.getController();
                controller.setUser(currentUser);
            }

            Stage stage = (Stage) messageLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 700));
            stage.setTitle(adminMode
                    ? "Administrator Dashboard"
                    : "Customer Dashboard");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
