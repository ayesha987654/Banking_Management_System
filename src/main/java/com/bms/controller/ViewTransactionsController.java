
package com.bms.controller;

import com.bms.dao.TransactionDAO;
import com.bms.model.Transaction;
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

public class ViewTransactionsController {

    @FXML private TableView<Transaction> transactionTable;

    @FXML private TableColumn<Transaction, Integer> idColumn;
    @FXML private TableColumn<Transaction, Integer> accountIdColumn;
    @FXML private TableColumn<Transaction, Integer> relatedAccountIdColumn;
    @FXML private TableColumn<Transaction, String> typeColumn;
    @FXML private TableColumn<Transaction, java.math.BigDecimal> amountColumn;
    @FXML private TableColumn<Transaction, java.math.BigDecimal> balanceColumn;
    @FXML private TableColumn<Transaction, java.time.LocalDateTime> dateColumn;

    @FXML private Label messageLabel;

    private final TransactionDAO transactionDAO = new TransactionDAO();

    private User currentUser;

    @FXML
    public void initialize() {

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionId"));

        accountIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("accountId"));

        relatedAccountIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("relatedAccountId"));

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionType"));

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount"));

        balanceColumn.setCellValueFactory(
                new PropertyValueFactory<>("resultingBalance"));

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionDate"));

        loadTransactions();
    }

    public void setUser(User user) {
        this.currentUser = user;
    }

    private void loadTransactions() {

        try {
            ObservableList<Transaction> transactions =
                    FXCollections.observableArrayList(
                            transactionDAO.getAllTransactions());

            transactionTable.setItems(transactions);

            messageLabel.setText(
                    transactions.size() + " transaction(s) found.");

        } catch (SQLException e) {
            messageLabel.setText("Unable to load transactions.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadTransactions();
    }

    @FXML
    private void handleBack() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/AdminDashboard.fxml"));

            Parent root = loader.load();

            AdminDashboardController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) transactionTable.getScene().getWindow();

            stage.setScene(new Scene(root, 1100, 700));
            stage.setTitle("Admin Dashboard");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Unable to return to dashboard.");
        }
    }
}
