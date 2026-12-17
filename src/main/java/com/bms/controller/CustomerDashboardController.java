
package com.bms.controller;

import com.bms.dao.AccountDAO;
import com.bms.model.BankAccount;
import com.bms.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class CustomerDashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label balanceLabel;

    @FXML
    private Label accountNumberLabel;

    @FXML
    private Label statusLabel;

    @FXML private TableView<BankAccount> accountsTable;

    @FXML private TableColumn<BankAccount, String> accountNumberColumn;
    @FXML private TableColumn<BankAccount, String> accountTypeColumn;
    @FXML private TableColumn<BankAccount, BigDecimal> accountBalanceColumn;
    @FXML private TableColumn<BankAccount, String> accountStatusColumn;

    @FXML
    private Button logoutButton;

    @FXML
    private Button depositButton;

    @FXML
    private Button withdrawButton;

    @FXML
    private Button transferButton;


    @FXML
    private Button miniStatementButton;


    @FXML
    private Button fullStatementButton;

    @FXML
    private Button myProfileButton;

    @FXML
    private Button changePasswordButton;


    @FXML
    private Button openAccountButton;

    @FXML
    private void handleOpenAccount() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/OpenAccount.fxml")
            );

            Parent root = loader.load();

            OpenAccountController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) openAccountButton.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 650));
            stage.setTitle("Open Bank Account");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleChangePassword() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/ChangePassword.fxml")
            );

            Parent root = loader.load();

            ChangePasswordController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) changePasswordButton.getScene().getWindow();
            stage.setScene(new Scene(root, 550, 500));
            stage.setTitle("Change Password");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleMyProfile() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/MyProfile.fxml")
            );

            Parent root = loader.load();

            MyProfileController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) myProfileButton.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.setTitle("My Profile");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }




    @FXML
    private void handleFullStatement() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/FullStatement.fxml")
            );

            Parent root = loader.load();

            FullStatementController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) fullStatementButton.getScene().getWindow();
            stage.setScene(new Scene(root, 950, 700));
            stage.setTitle("Full Account Statement");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }





    @FXML
    private void handleMiniStatement() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/MiniStatement.fxml")
            );

            Parent root = loader.load();

            MiniStatementController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) miniStatementButton.getScene().getWindow();
            stage.setScene(new Scene(root, 850, 600));
            stage.setTitle("Mini Statement");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }








    @FXML
    private void handleTransfer() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/Transfer.fxml")
            );

            Parent root = loader.load();

            TransferController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) transferButton.getScene().getWindow();
            stage.setScene(new Scene(root, 550, 600));
            stage.setTitle("Transfer Money");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }










    private final AccountDAO accountDAO = new AccountDAO();

    private User currentUser;

    public void setUser(User user) {
        accountNumberColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getAccountNumber()));

        accountTypeColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getAccountType()));

        accountBalanceColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        cell.getValue().getBalance()));

        accountStatusColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getStatus()));
        this.currentUser = user;

        welcomeLabel.setText("Welcome, " + user.getUsername());

        loadAccountInformation();
    }

    private void loadAccountInformation() {

        try {
            int customerId = currentUser.getCustomer().getCustomerId();

            List<BankAccount> accounts =
                    accountDAO.getAccountsByCustomer(customerId);

            accountsTable.getItems().setAll(accounts);

            System.out.println("Customer ID: " + customerId);
            System.out.println("Accounts loaded: " + accounts.size());

            for (BankAccount account : accounts) {
                System.out.println(account.getAccountNumber()
                        + " | " + account.getAccountType()
                        + " | " + account.getBalance()
                        + " | " + account.getStatus());
            }

            if (accounts.isEmpty()) {
                balanceLabel.setText("PKR 0.00");
                accountNumberLabel.setText("No accounts found");
                statusLabel.setText("N/A");
                return;
            }

            BigDecimal totalBalance = BigDecimal.ZERO;

            for (BankAccount account : accounts) {
                totalBalance = totalBalance.add(account.getBalance());
            }

            BankAccount firstAccount = accounts.get(0);

            balanceLabel.setText(
                    "PKR " + totalBalance.toPlainString()
            );

            accountNumberLabel.setText(
                    firstAccount.getAccountNumber()
            );

            statusLabel.setText(
                    firstAccount.getStatus()
            );

        } catch (SQLException e) {
            balanceLabel.setText("Unable to load");
            accountNumberLabel.setText("Database error");
            statusLabel.setText("Error");

            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/Login.fxml")
            );

            Parent root = loader.load();

            Stage stage = (Stage) logoutButton.getScene().getWindow();

            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Banking Management System");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeposit() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/Deposit.fxml")
            );

            Parent root = loader.load();

            DepositController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) depositButton.getScene().getWindow();

            stage.setScene(new Scene(root, 500, 450));
            stage.setTitle("Deposit Money");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleWithdraw() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/Withdraw.fxml")
            );

            Parent root = loader.load();

            WithdrawController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) withdrawButton.getScene().getWindow();

            stage.setScene(new Scene(root, 500, 450));
            stage.setTitle("Withdraw Money");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}
