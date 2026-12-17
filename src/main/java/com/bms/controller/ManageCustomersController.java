
package com.bms.controller;

import com.bms.dao.CustomerDAO;
import com.bms.model.Customer;
import com.bms.model.User;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class ManageCustomersController {

    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, Integer> idColumn;
    @FXML private TableColumn<Customer, String> nameColumn;
    @FXML private TableColumn<Customer, String> emailColumn;
    @FXML private TableColumn<Customer, String> phoneColumn;
    @FXML private TableColumn<Customer, String> addressColumn;
    @FXML private Label messageLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private User currentUser;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));

        loadCustomers();
    }

    public void setUser(User user) {
        this.currentUser = user;
    }

    private void loadCustomers() {
        try {
            ObservableList<Customer> customers =
                    FXCollections.observableArrayList(customerDAO.getAllCustomers());

            customerTable.setItems(customers);
            messageLabel.setText(customers.size() + " customer(s) found.");

        } catch (SQLException e) {
            messageLabel.setText("Unable to load customers.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadCustomers();
    }


    @FXML
    private void handleAddCustomer() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/AddCustomer.fxml")
            );

            Parent root = loader.load();

            AddCustomerController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) customerTable.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 550));
            stage.setTitle("Add New Customer");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to open Add Customer form.");
        }
    }



    @FXML
    private void handleUpdateCustomer() {

        Customer selectedCustomer = customerTable.getSelectionModel().getSelectedItem();

        if (selectedCustomer == null) {
            messageLabel.setText("Please select a customer from the table first.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/UpdateCustomer.fxml")
            );

            Parent root = loader.load();

            UpdateCustomerController controller = loader.getController();
            controller.setCustomer(selectedCustomer);
            controller.setUser(currentUser);

            Stage stage = (Stage) customerTable.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 550));
            stage.setTitle("Update Customer");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to open Update Customer form.");
        }
    }




    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/AdminDashboard.fxml"));

            Parent root = loader.load();

            AdminDashboardController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) customerTable.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 700));
            stage.setTitle("Admin Dashboard");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to return to dashboard.");
        }
    }
}
