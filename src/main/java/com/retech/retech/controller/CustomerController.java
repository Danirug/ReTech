package com.retech.retech.controller;

import com.retech.retech.model.Customer;
import com.retech.retech.service.CustomerService;
import com.retech.retech.service.ValidationException;
import com.retech.retech.util.AlertUtil;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class CustomerController {

    @FXML
    private TextField customerIdField;
    @FXML
    private TextField fullNameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextArea addressArea;
    @FXML
    private TextField searchField;
    @FXML
    private Button addButton;
    @FXML
    private Button updateButton;
    @FXML
    private Button deleteButton;
    @FXML
    private TableView<Customer> customerTable;

    private final CustomerService customerService = new CustomerService();
    // All customers from the database; the table shows a filtered view of this list.
    private final ObservableList<Customer> customers = FXCollections.observableArrayList();
    private final FilteredList<Customer> filteredCustomers = new FilteredList<>(customers);

    @FXML
    private void initialize() {
        customerTable.setItems(filteredCustomers);

        // Re-filter the table every time the search text changes.
        searchField.textProperty().addListener((obs, oldText, newText) ->
                filteredCustomers.setPredicate(customer -> matchesSearch(customer, newText)));

        // Selecting a row copies it into the form for editing.
        customerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            } else {
                clearFields();
            }
        });

        // Add is for new customers only; Update/Delete need a selected row.
        BooleanBinding noSelection = customerTable.getSelectionModel().selectedItemProperty().isNull();
        addButton.disableProperty().bind(noSelection.not());
        updateButton.disableProperty().bind(noSelection);
        deleteButton.disableProperty().bind(noSelection);

        loadCustomers();
    }

    @FXML
    private void handleAdd() {
        try {
            Customer customer = customerService.addCustomer(
                    fullNameField.getText(), emailField.getText(), phoneField.getText(), addressArea.getText());
            AlertUtil.showInfo("Customer added", "Customer " + customer.getCustomerId() + " was added successfully.");
            handleClear();
            loadCustomers();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Invalid input", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not add customer:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        try {
            customerService.updateCustomer(selected.getCustomerId(),
                    fullNameField.getText(), emailField.getText(), phoneField.getText(), addressArea.getText());
            AlertUtil.showInfo("Customer updated", "Customer " + selected.getCustomerId() + " was updated successfully.");
            handleClear();
            loadCustomers();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Invalid input", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not update customer:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (!AlertUtil.confirm("Delete customer", "Delete customer " + selected + "?\nThis cannot be undone.")) {
            return;
        }
        try {
            customerService.deleteCustomer(selected.getCustomerId());
            AlertUtil.showInfo("Customer deleted", "Customer " + selected.getCustomerId() + " was deleted.");
            handleClear();
            loadCustomers();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Cannot delete", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not delete customer:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        customerTable.getSelectionModel().clearSelection();
        clearFields();
        fullNameField.requestFocus();
    }

    private void loadCustomers() {
        try {
            customers.setAll(customerService.getAllCustomers());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load customers:\n" + e.getMessage());
        }
    }

    /** Case-insensitive match on customer ID, name or phone. */
    private boolean matchesSearch(Customer customer, String text) {
        if (text == null || text.isBlank()) {
            return true;
        }
        String keyword = text.trim().toLowerCase();
        return customer.getCustomerId().toLowerCase().contains(keyword)
                || customer.getFullName().toLowerCase().contains(keyword)
                || customer.getPhone().contains(keyword);
    }

    private void fillForm(Customer customer) {
        customerIdField.setText(customer.getCustomerId());
        fullNameField.setText(customer.getFullName());
        emailField.setText(customer.getEmail());
        phoneField.setText(customer.getPhone());
        addressArea.setText(customer.getAddress());
    }

    private void clearFields() {
        customerIdField.clear();
        fullNameField.clear();
        emailField.clear();
        phoneField.clear();
        addressArea.clear();
    }
}
