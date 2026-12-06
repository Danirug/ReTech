package com.retech.retech.controller;

import com.retech.retech.model.Customer;
import com.retech.retech.service.CustomerService;
import com.retech.retech.service.ValidationException;
import com.retech.retech.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;

public class CustomerController extends CrudController<Customer> {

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

    @FXML
    private void initialize() {
        setupTable(customerTable, searchField, addButton, updateButton, deleteButton);
    }

    @FXML
    private void handleAdd() {
        try {
            Customer customer = customerService.addCustomer(
                    fullNameField.getText(), emailField.getText(), phoneField.getText(), addressArea.getText());
            AlertUtil.showInfo("Customer added", "Customer " + customer.getCustomerId() + " was added successfully.");
            handleClear();
            refresh();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Invalid input", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not add customer:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Customer selected = getSelected();
        try {
            customerService.updateCustomer(selected.getCustomerId(),
                    fullNameField.getText(), emailField.getText(), phoneField.getText(), addressArea.getText());
            AlertUtil.showInfo("Customer updated", "Customer " + selected.getCustomerId() + " was updated successfully.");
            handleClear();
            refresh();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Invalid input", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not update customer:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Customer selected = getSelected();
        if (!AlertUtil.confirm("Delete customer", "Delete customer " + selected + "?\nThis cannot be undone.")) {
            return;
        }
        try {
            customerService.deleteCustomer(selected.getCustomerId());
            AlertUtil.showInfo("Customer deleted", "Customer " + selected.getCustomerId() + " was deleted.");
            handleClear();
            refresh();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Cannot delete", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not delete customer:\n" + e.getMessage());
        }
    }

    @Override
    protected List<Customer> loadItems() throws SQLException {
        return customerService.getAllCustomers();
    }

    /** Matches on customer ID, name or phone. */
    @Override
    protected boolean matchesSearch(Customer customer, String keyword) {
        return customer.getCustomerId().toLowerCase().contains(keyword)
                || customer.getFullName().toLowerCase().contains(keyword)
                || customer.getPhone().contains(keyword);
    }

    @Override
    protected void fillForm(Customer customer) {
        customerIdField.setText(customer.getCustomerId());
        fullNameField.setText(customer.getFullName());
        emailField.setText(customer.getEmail());
        phoneField.setText(customer.getPhone());
        addressArea.setText(customer.getAddress());
    }

    @Override
    protected void clearFields() {
        customerIdField.clear();
        fullNameField.clear();
        emailField.clear();
        phoneField.clear();
        addressArea.clear();
    }
}
