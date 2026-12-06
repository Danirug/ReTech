package com.retech.retech.controller;

import com.retech.retech.model.Customer;
import com.retech.retech.model.Repair;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.service.CustomerService;
import com.retech.retech.service.RepairService;
import com.retech.retech.service.ValidationException;
import com.retech.retech.util.AlertUtil;
import com.retech.retech.util.DateUtil;
import com.retech.retech.util.MoneyUtil;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;

public class RepairRegistrationController {

    @FXML
    private TextField repairIdField;
    @FXML
    private TextField statusField;
    @FXML
    private ComboBox<Customer> customerCombo;
    @FXML
    private Label noCustomersLabel;
    @FXML
    private ComboBox<String> deviceTypeCombo;
    @FXML
    private TextField brandField;
    @FXML
    private TextField modelField;
    @FXML
    private TextField serialNumberField;
    @FXML
    private TextArea reportedFaultArea;
    @FXML
    private DatePicker receivedDatePicker;
    @FXML
    private DatePicker estimatedCompletionPicker;
    @FXML
    private ComboBox<String> technicianCombo;
    @FXML
    private TextField estimatedChargeField;

    private final RepairService repairService = new RepairService();
    private final CustomerService customerService = new CustomerService();

    @FXML
    private void initialize() {
        deviceTypeCombo.getItems().setAll(Repair.DEVICE_TYPES);
        technicianCombo.getItems().setAll(Repair.TECHNICIANS);
        DateUtil.useIsoFormat(receivedDatePicker, estimatedCompletionPicker);
        statusField.setText(RepairStatus.RECEIVED.getDisplayName());
        loadCustomers();
        handleClear();
    }

    @FXML
    private void handleRegister() {
        try {
            Repair repair = repairService.registerRepair(
                    customerCombo.getValue(), deviceTypeCombo.getValue(),
                    brandField.getText(), modelField.getText(), serialNumberField.getText(),
                    reportedFaultArea.getText(), receivedDatePicker.getValue(), estimatedCompletionPicker.getValue(),
                    technicianCombo.getValue(), estimatedChargeField.getText());
            AlertUtil.showInfo("Repair registered",
                    "Repair " + repair.getRepairId() + " registered for " + customerCombo.getValue() + ".\n"
                            + "Device: " + repair.getDevice() + "\n"
                            + "Estimated charge: LKR " + MoneyUtil.format(repair.getEstimatedCharge()) + "\n"
                            + "Status: " + repair.getStatus());
            handleClear();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Invalid input", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not register repair:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        customerCombo.setValue(null);
        deviceTypeCombo.setValue(null);
        brandField.clear();
        modelField.clear();
        serialNumberField.clear();
        reportedFaultArea.clear();
        receivedDatePicker.setValue(LocalDate.now());
        estimatedCompletionPicker.setValue(null);
        technicianCombo.setValue(null);
        estimatedChargeField.clear();
        showNextRepairId();
    }

    private void loadCustomers() {
        try {
            customerCombo.getItems().setAll(customerService.getAllCustomers());
            noCustomersLabel.setVisible(customerCombo.getItems().isEmpty());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load customers:\n" + e.getMessage());
        }
    }

    private void showNextRepairId() {
        try {
            repairIdField.setText(repairService.previewNextId());
        } catch (SQLException e) {
            repairIdField.setText("");
            AlertUtil.showError("Database error", "Could not generate repair ID:\n" + e.getMessage());
        }
    }
}
