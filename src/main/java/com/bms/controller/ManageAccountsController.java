package com.bms.controller;

import com.bms.dao.AccountDAO;
import com.bms.dao.CustomerDAO;
import com.bms.model.BankAccount;
import com.bms.model.Customer;
import com.bms.model.User;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ManageAccountsController {

    @FXML private TableView<BankAccount> accountTable;
    @FXML private TableColumn<BankAccount, Number> idColumn;
    @FXML private TableColumn<BankAccount, String> numberColumn;
    @FXML private TableColumn<BankAccount, Number> customerIdColumn;
    @FXML private TableColumn<BankAccount, String> typeColumn;
    @FXML private TableColumn<BankAccount, BigDecimal> balanceColumn;
    @FXML private TableColumn<BankAccount, String> statusColumn;
    @FXML private Label messageLabel;

    private final AccountDAO accountDAO = new AccountDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    private User currentUser;

    @FXML
    public void initialize() {

        idColumn.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getAccountId()));

        numberColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAccountNumber()));

        customerIdColumn.setCellValueFactory(data ->
                new SimpleIntegerProperty(
                        data.getValue().getCustomer().getCustomerId()));

        typeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAccountType()));

        balanceColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getBalance()));

        statusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(data.getValue().getStatus())));

        loadAccounts();
    }

    public void setUser(User user) {
        this.currentUser = user;
    }

    private void loadAccounts() {

        try {
            List<BankAccount> allAccounts = new ArrayList<>();

            List<Customer> customers = customerDAO.getAllCustomers();

            for (Customer customer : customers) {
                allAccounts.addAll(
                        accountDAO.getAccountsByCustomer(customer.getCustomerId()));
            }

            ObservableList<BankAccount> accounts =
                    FXCollections.observableArrayList(allAccounts);

            accountTable.setItems(accounts);

            messageLabel.setText(accounts.size() + " account(s) found.");

        } catch (SQLException e) {
            messageLabel.setText("Unable to load accounts.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadAccounts();
    }

    @FXML
    private void handleBack() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/AdminDashboard.fxml"));

            Parent root = loader.load();

            AdminDashboardController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) accountTable.getScene().getWindow();

            stage.setScene(new Scene(root, 1100, 700));
            stage.setTitle("Admin Dashboard");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to return to dashboard.");
        }
    }


    @FXML
    private void handleFreeze() {
        updateSelectedAccountStatus("FROZEN");
    }

    @FXML
    private void handleActivate() {
        updateSelectedAccountStatus("ACTIVE");
    }

    @FXML
    private void handleClose() {
        updateSelectedAccountStatus("CLOSED");
    }

    private void updateSelectedAccountStatus(String status) {

        BankAccount selectedAccount = accountTable.getSelectionModel().getSelectedItem();

        if (selectedAccount == null) {
            messageLabel.setText("Please select an account first.");
            return;
        }

        try {
            accountDAO.updateStatus(selectedAccount.getAccountId(), status);

            messageLabel.setText(
                    "Account " + selectedAccount.getAccountNumber()
                            + " status updated to " + status + ".");

            loadAccounts();

        } catch (SQLException e) {
            messageLabel.setText("Unable to update account status.");
            e.printStackTrace();
        }
    }




}
