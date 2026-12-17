
package com.bms.controller;

import com.bms.model.User;
import com.bms.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {

        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            User user = authService.login(username, password);

            if (user != null) {

                System.out.println("Logged in successfully!");
                System.out.println("Username: " + user.getUsername());
                System.out.println("Role: " + user.getRole());

                if ("CUSTOMER".equalsIgnoreCase(user.getRole())) {

                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource("/fxml/CustomerDashboard.fxml")
                    );

                    Parent root = loader.load();

                    CustomerDashboardController controller =
                            loader.getController();

                    controller.setUser(user);

                    Stage stage = (Stage) usernameField.getScene().getWindow();
                    stage.setScene(new Scene(root, 1100, 700));
                    stage.setTitle("Customer Dashboard");
                    stage.centerOnScreen();

                } else if ("ADMIN".equalsIgnoreCase(user.getRole())) {

                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource("/fxml/AdminDashboard.fxml")
                    );

                    Parent root = loader.load();

                    AdminDashboardController controller = loader.getController();
                    controller.setUser(user);

                    Stage stage = (Stage) usernameField.getScene().getWindow();
                    stage.setScene(new Scene(root, 1100, 700));
                    stage.setTitle("Admin Dashboard");
                    stage.centerOnScreen();

                } else {
                    messageLabel.setStyle("-fx-text-fill: red;");
                    messageLabel.setText("Invalid user role.");
                }

            } else {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Invalid username or password.");
            }

        } catch (IllegalArgumentException e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText(e.getMessage());

        } catch (SQLException | IOException e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Unable to open dashboard. Please try again.");
            e.printStackTrace();
        }
    }
}
