package com.retech.retech.controller;

import com.retech.retech.model.Repair;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.service.RepairService;
import com.retech.retech.service.ValidationException;
import com.retech.retech.util.AlertUtil;
import com.retech.retech.util.MoneyUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

public class RepairManagementController {

    private static final String ALL_STATUSES = "All statuses";

    // Filter bar and table
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> statusFilterCombo;
    @FXML
    private TableView<Repair> repairTable;
    @FXML
    private TableColumn<Repair, RepairStatus> statusColumn;

    // Details panel
    @FXML
    private VBox detailsPane;
    @FXML
    private Label detailsTitleLabel;
    @FXML
    private Label customerLabel;
    @FXML
    private Label deviceLabel;
    @FXML
    private Label serialLabel;
    @FXML
    private Label faultLabel;
    @FXML
    private Label receivedLabel;
    @FXML
    private Label estimatedLabel;
    @FXML
    private Label technicianLabel;
    @FXML
    private Label estimatedChargeLabel;
    @FXML
    private Label invoiceLabel;

    // Editable details
    @FXML
    private VBox editSection;
    @FXML
    private TextArea diagnosisArea;
    @FXML
    private TextField serviceChargeField;
    @FXML
    private TextArea notesArea;

    // Status
    @FXML
    private VBox statusSection;
    @FXML
    private Label currentStatusLabel;
    @FXML
    private ComboBox<RepairStatus> newStatusCombo;
    @FXML
    private Label lockedLabel;

    private final RepairService repairService = new RepairService();
    private final ObservableList<Repair> repairs = FXCollections.observableArrayList();
    private final FilteredList<Repair> filteredRepairs = new FilteredList<>(repairs);

    @FXML
    private void initialize() {
        repairTable.setItems(filteredRepairs);
        statusColumn.setCellFactory(column -> new StatusTableCell<>());

        statusFilterCombo.getItems().add(ALL_STATUSES);
        for (RepairStatus status : RepairStatus.values()) {
            statusFilterCombo.getItems().add(status.getDisplayName());
        }
        statusFilterCombo.setValue(ALL_STATUSES);

        // Search text and status filter are combined into one predicate.
        searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        statusFilterCombo.valueProperty().addListener((obs, oldValue, newValue) -> applyFilter());

        repairTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> showDetails(selected));
        detailsPane.disableProperty().bind(repairTable.getSelectionModel().selectedItemProperty().isNull());

        loadRepairs(null);
    }

    @FXML
    private void handleSaveDetails() {
        Repair selected = repairTable.getSelectionModel().getSelectedItem();
        try {
            repairService.updateDetails(selected.getRepairId(),
                    diagnosisArea.getText(), serviceChargeField.getText(), notesArea.getText());
            AlertUtil.showInfo("Repair updated", "Details for repair " + selected.getRepairId() + " were saved.");
            loadRepairs(selected.getRepairId());
        } catch (ValidationException e) {
            AlertUtil.showWarning("Invalid input", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not save repair details:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleUpdateStatus() {
        Repair selected = repairTable.getSelectionModel().getSelectedItem();
        RepairStatus newStatus = newStatusCombo.getValue();
        if (newStatus == RepairStatus.CANCELLED && !AlertUtil.confirm("Cancel repair",
                "Cancel repair " + selected.getRepairId() + "?\n"
                        + "Any allocated spare parts will be returned to stock. This cannot be undone.")) {
            return;
        }
        try {
            int restoredUnits = repairService.updateStatus(selected.getRepairId(), newStatus);
            String message = "Repair " + selected.getRepairId() + " is now " + newStatus + ".";
            if (restoredUnits > 0) {
                message += "\n" + restoredUnits + " allocated part unit(s) were returned to stock.";
            }
            AlertUtil.showInfo("Status updated", message);
            loadRepairs(selected.getRepairId());
        } catch (ValidationException e) {
            AlertUtil.showWarning("Status not changed", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not update status:\n" + e.getMessage());
        }
    }

    /** Reloads repairs from the database and re-selects the given repair so its details stay visible. */
    private void loadRepairs(String repairIdToSelect) {
        try {
            repairs.setAll(repairService.getAllRepairs());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load repairs:\n" + e.getMessage());
            return;
        }
        if (repairIdToSelect != null) {
            for (Repair repair : filteredRepairs) {
                if (repair.getRepairId().equals(repairIdToSelect)) {
                    repairTable.getSelectionModel().select(repair);
                    return;
                }
            }
        }
    }

    private void applyFilter() {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String statusFilter = statusFilterCombo.getValue();
        filteredRepairs.setPredicate(repair ->
                matchesStatus(repair, statusFilter) && matchesSearch(repair, keyword));
    }

    private boolean matchesStatus(Repair repair, String statusFilter) {
        return statusFilter == null || statusFilter.equals(ALL_STATUSES)
                || repair.getStatus().getDisplayName().equals(statusFilter);
    }

    /** Matches on repair ID, customer (ID or name) or device (brand, model, type, serial). */
    private boolean matchesSearch(Repair repair, String keyword) {
        if (keyword.isEmpty()) {
            return true;
        }
        return repair.getRepairId().toLowerCase().contains(keyword)
                || repair.getCustomerId().toLowerCase().contains(keyword)
                || repair.getCustomerName().toLowerCase().contains(keyword)
                || repair.getDevice().toLowerCase().contains(keyword)
                || (repair.getSerialNumber() != null && repair.getSerialNumber().toLowerCase().contains(keyword));
    }

    private void showDetails(Repair repair) {
        if (repair == null) {
            clearDetails();
            return;
        }
        detailsTitleLabel.setText("Repair Details - " + repair.getRepairId());
        customerLabel.setText(repair.getCustomerId() + " - " + repair.getCustomerName());
        deviceLabel.setText(repair.getDevice());
        serialLabel.setText(repair.getSerialNumber() == null ? "-" : repair.getSerialNumber());
        faultLabel.setText(repair.getReportedFault());
        receivedLabel.setText(repair.getReceivedDate().toString());
        estimatedLabel.setText(repair.getEstimatedCompletionDate().toString());
        technicianLabel.setText(repair.getTechnician());
        estimatedChargeLabel.setText("LKR " + MoneyUtil.format(repair.getEstimatedCharge()));
        invoiceLabel.setText(repair.isInvoiced() ? repair.getInvoiceId() : "Not invoiced");

        diagnosisArea.setText(repair.getDiagnosis());
        serviceChargeField.setText(repair.getServiceCharge() == null ? "" : String.valueOf(repair.getServiceCharge()));
        notesArea.setText(repair.getTechnicianNotes());

        StatusTableCell.applyStatusStyle(currentStatusLabel, repair.getStatus());
        List<RepairStatus> allowed = repairService.getAllowedNextStatuses(repair);
        newStatusCombo.getItems().setAll(allowed);
        newStatusCombo.setValue(allowed.isEmpty() ? null : allowed.get(0));

        // Lock the parts of the panel that can no longer be changed.
        editSection.setDisable(!repairService.canEditDetails(repair));
        statusSection.setDisable(allowed.isEmpty());
        if (repair.getStatus().isClosed()) {
            lockedLabel.setText("This repair is " + repair.getStatus() + " and can no longer be changed.");
        } else if (repair.isInvoiced()) {
            lockedLabel.setText("Invoiced: details are locked. It can now be marked as Collected.");
        } else {
            lockedLabel.setText("");
        }
    }

    private void clearDetails() {
        detailsTitleLabel.setText("Repair Details - select a repair");
        for (Label label : List.of(customerLabel, deviceLabel, serialLabel, faultLabel, receivedLabel,
                estimatedLabel, technicianLabel, estimatedChargeLabel, invoiceLabel)) {
            label.setText("");
        }
        diagnosisArea.clear();
        serviceChargeField.clear();
        notesArea.clear();
        currentStatusLabel.setText("");
        currentStatusLabel.getStyleClass().removeIf(styleClass -> styleClass.startsWith("status-"));
        newStatusCombo.getItems().clear();
        lockedLabel.setText("");
    }
}
