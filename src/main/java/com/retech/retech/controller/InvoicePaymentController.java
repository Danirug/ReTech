package com.retech.retech.controller;

import com.retech.retech.model.Invoice;
import com.retech.retech.model.PartAllocation;
import com.retech.retech.model.PaymentMethod;
import com.retech.retech.model.Repair;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.service.AllocationService;
import com.retech.retech.service.InvoiceService;
import com.retech.retech.service.RepairService;
import com.retech.retech.service.ValidationException;
import com.retech.retech.util.AlertUtil;
import com.retech.retech.util.MoneyUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;

public class InvoicePaymentController {

    @FXML
    private ComboBox<Repair> repairCombo;
    @FXML
    private Label customerLabel;
    @FXML
    private Label deviceLabel;
    @FXML
    private Label technicianLabel;
    @FXML
    private Label diagnosisLabel;
    @FXML
    private Label paymentStatusLabel;

    @FXML
    private TableView<PartAllocation> partsTable;
    @FXML
    private TableColumn<PartAllocation, Double> unitPriceColumn;
    @FXML
    private TableColumn<PartAllocation, Double> lineTotalColumn;

    @FXML
    private VBox paymentPane;
    @FXML
    private VBox paymentInputs;
    @FXML
    private VBox methodInputs;
    @FXML
    private TextField serviceChargeField;
    @FXML
    private Label serviceChargeHint;
    @FXML
    private Label partsTotalLabel;
    @FXML
    private Label grandTotalLabel;
    @FXML
    private ComboBox<PaymentMethod> methodCombo;
    @FXML
    private TextField amountPaidField;
    @FXML
    private Label changeLabel;
    @FXML
    private Button payButton;
    @FXML
    private Button viewInvoiceButton;
    @FXML
    private Button collectButton;

    private final InvoiceService invoiceService = new InvoiceService();
    private final AllocationService allocationService = new AllocationService();
    private final RepairService repairService = new RepairService();
    private final ObservableList<PartAllocation> parts = FXCollections.observableArrayList();

    private Repair currentRepair;
    private Invoice currentInvoice; // null while the repair is unpaid
    private double partsTotal;

    @FXML
    private void initialize() {
        partsTable.setItems(parts);
        unitPriceColumn.setCellFactory(column -> new MoneyTableCell<>());
        lineTotalColumn.setCellFactory(column -> new MoneyTableCell<>());
        methodCombo.getItems().setAll(PaymentMethod.values());

        repairCombo.valueProperty().addListener((obs, oldValue, repair) -> showRepair(repair));

        // Recalculate the grand total and change whenever an input changes.
        serviceChargeField.textProperty().addListener((obs, oldValue, text) -> updateTotals());
        amountPaidField.textProperty().addListener((obs, oldValue, text) -> updateTotals());
        methodCombo.valueProperty().addListener((obs, oldValue, method) -> {
            prefillCardAmount(method);
            updateTotals();
        });

        paymentPane.disableProperty().bind(repairCombo.valueProperty().isNull());
        loadRepairs(null);
    }

    @FXML
    private void handlePay() {
        try {
            Invoice invoice = invoiceService.payInvoice(currentRepair, serviceChargeField.getText(),
                    methodCombo.getValue(), amountPaidField.getText());
            String message = "Payment saved. Invoice " + invoice.getInvoiceId() + " generated.\n"
                    + "Grand total: LKR " + MoneyUtil.format(invoice.getGrandTotal());
            if (invoice.getPaymentMethod() == PaymentMethod.CASH) {
                message += "\nChange to give: LKR " + MoneyUtil.format(invoice.getChangeGiven());
            }
            AlertUtil.showInfo("Payment successful", message);
            loadRepairs(currentRepair.getRepairId());
            handleViewInvoice();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Payment rejected", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not save the payment:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleViewInvoice() {
        if (currentInvoice == null) {
            return;
        }
        try {
            InvoiceViewController.show(currentInvoice, currentRepair,
                    invoiceService.findCustomer(currentRepair.getCustomerId()).orElse(null), parts);
        } catch (IOException | SQLException e) {
            AlertUtil.showError("Invoice", "Could not open the invoice:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleMarkCollected() {
        String repairId = currentRepair.getRepairId();
        if (!AlertUtil.confirm("Mark as collected", "Confirm that the customer has collected the device for repair "
                + repairId + "?")) {
            return;
        }
        try {
            repairService.updateStatus(repairId, RepairStatus.COLLECTED);
            AlertUtil.showInfo("Repair collected", "Repair " + repairId + " is now Collected.");
            loadRepairs(null);
        } catch (ValidationException e) {
            AlertUtil.showWarning("Cannot mark as collected", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not update the repair:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        repairCombo.setValue(null);
    }

    /** Reloads the Ready for Collection repairs and optionally re-selects one. */
    private void loadRepairs(String repairIdToSelect) {
        try {
            repairCombo.getItems().setAll(invoiceService.getRepairsReadyForCollection());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load repairs:\n" + e.getMessage());
            return;
        }
        repairCombo.setPromptText(repairCombo.getItems().isEmpty()
                ? "No repairs are Ready for Collection" : "Select a repair");
        Repair toSelect = null;
        for (Repair repair : repairCombo.getItems()) {
            if (repair.getRepairId().equals(repairIdToSelect)) {
                toSelect = repair;
            }
        }
        repairCombo.setValue(null); // forces showRepair to run even if the same repair is selected again
        repairCombo.setValue(toSelect);
    }

    private void showRepair(Repair repair) {
        currentRepair = repair;
        currentInvoice = null;
        if (repair == null) {
            clearDisplay();
            return;
        }
        try {
            parts.setAll(invoiceService.getPartsUsed(repair.getRepairId()));
            currentInvoice = invoiceService.findInvoice(repair.getRepairId()).orElse(null);
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load the repair:\n" + e.getMessage());
            return;
        }
        partsTotal = allocationService.calculatePartsTotal(parts);

        customerLabel.setText(repair.getCustomerId() + " - " + repair.getCustomerName());
        deviceLabel.setText(repair.getDevice());
        technicianLabel.setText(repair.getTechnician());
        diagnosisLabel.setText(repair.getDiagnosis() == null ? "-" : repair.getDiagnosis());

        if (currentInvoice != null) {
            showPaidInvoice();
        } else {
            showUnpaid();
        }
        updateTotals();
    }

    /** Paid repairs: show the saved payment, lock the inputs and allow viewing the invoice / collection. */
    private void showPaidInvoice() {
        paymentStatusLabel.setText("PAID - Invoice " + currentInvoice.getInvoiceId());
        paymentStatusLabel.getStyleClass().setAll("label", "paid-label");
        serviceChargeField.setText(String.valueOf(currentInvoice.getServiceCharge()));
        serviceChargeHint.setText("");
        methodCombo.setValue(currentInvoice.getPaymentMethod());
        amountPaidField.setText(String.valueOf(currentInvoice.getAmountPaid()));
        paymentInputs.setDisable(true);
        methodInputs.setDisable(true);
        payButton.setDisable(true);
        viewInvoiceButton.setDisable(false);
        collectButton.setDisable(false);
    }

    private void showUnpaid() {
        paymentStatusLabel.setText("Awaiting payment");
        paymentStatusLabel.getStyleClass().setAll("label", "unpaid-label");
        boolean chargeAlreadySet = currentRepair.getServiceCharge() != null;
        serviceChargeField.setText(chargeAlreadySet ? String.valueOf(currentRepair.getServiceCharge()) : "");
        serviceChargeField.setEditable(!chargeAlreadySet);
        serviceChargeHint.setText(chargeAlreadySet
                ? "Set in Repair Management." : "Not set yet - enter the final service charge.");
        methodCombo.setValue(null);
        amountPaidField.clear();
        paymentInputs.setDisable(false);
        methodInputs.setDisable(false);
        payButton.setDisable(false);
        viewInvoiceButton.setDisable(true);
        collectButton.setDisable(true);
    }

    /** Live preview of grand total and change; the service re-checks everything when saving. */
    private void updateTotals() {
        if (currentRepair == null) {
            return;
        }
        partsTotalLabel.setText("LKR " + MoneyUtil.format(partsTotal));
        if (currentInvoice != null) {
            grandTotalLabel.setText("LKR " + MoneyUtil.format(currentInvoice.getGrandTotal()));
            changeLabel.setText("LKR " + MoneyUtil.format(currentInvoice.getChangeGiven()));
            return;
        }
        Double grandTotal = previewGrandTotal();
        grandTotalLabel.setText(grandTotal == null ? "-" : "LKR " + MoneyUtil.format(grandTotal));

        PaymentMethod method = methodCombo.getValue();
        Double amountPaid = parseAmount(amountPaidField.getText());
        if (grandTotal == null || method == null || amountPaid == null) {
            changeLabel.setText("-");
            return;
        }
        try {
            double change = invoiceService.calculateChange(method, grandTotal, amountPaid);
            changeLabel.setText(method == PaymentMethod.CARD ? "No change (card)" : "LKR " + MoneyUtil.format(change));
        } catch (ValidationException e) {
            changeLabel.setText(e.getMessage());
        }
    }

    private Double previewGrandTotal() {
        Double serviceCharge = currentRepair.getServiceCharge() != null
                ? currentRepair.getServiceCharge()
                : parseAmount(serviceChargeField.getText());
        return serviceCharge == null ? null : invoiceService.calculateGrandTotal(partsTotal, serviceCharge);
    }

    /** For card payments the amount must equal the grand total, so fill it in automatically. */
    private void prefillCardAmount(PaymentMethod method) {
        if (method == PaymentMethod.CARD && currentInvoice == null) {
            Double grandTotal = previewGrandTotal();
            if (grandTotal != null) {
                amountPaidField.setText(String.format("%.2f", grandTotal));
            }
        }
    }

    /** Returns the amount, or null if the text is not a valid non-negative number. */
    private Double parseAmount(String text) {
        try {
            double value = Double.parseDouble(text.trim());
            return value >= 0 ? value : null;
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }

    private void clearDisplay() {
        parts.clear();
        for (Label label : new Label[]{customerLabel, deviceLabel, technicianLabel, diagnosisLabel,
                paymentStatusLabel, serviceChargeHint}) {
            label.setText("");
        }
        partsTotalLabel.setText("-");
        grandTotalLabel.setText("-");
        changeLabel.setText("-");
        serviceChargeField.clear();
        methodCombo.setValue(null);
        amountPaidField.clear();
        viewInvoiceButton.setDisable(true);
        collectButton.setDisable(true);
    }
}
