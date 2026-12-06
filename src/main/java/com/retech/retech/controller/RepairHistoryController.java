package com.retech.retech.controller;

import com.retech.retech.model.Invoice;
import com.retech.retech.model.PartAllocation;
import com.retech.retech.model.Repair;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.service.AllocationService;
import com.retech.retech.service.InvoiceService;
import com.retech.retech.service.RepairService;
import com.retech.retech.util.AlertUtil;
import com.retech.retech.util.DateUtil;
import com.retech.retech.util.MoneyUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RepairHistoryController {

    private static final String ALL_STATUSES = "All statuses";

    // Filters
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> statusFilterCombo;
    @FXML
    private DatePicker fromDatePicker;
    @FXML
    private DatePicker toDatePicker;
    @FXML
    private Label filterMessageLabel;

    // History table
    @FXML
    private TableView<Repair> historyTable;
    @FXML
    private TableColumn<Repair, RepairStatus> statusColumn;
    @FXML
    private TableColumn<Repair, Double> invoiceTotalColumn;

    // Details of the selected repair
    @FXML
    private VBox detailsPane;
    @FXML
    private Label detailsTitleLabel;
    @FXML
    private Label customerLabel;
    @FXML
    private Label deviceLabel;
    @FXML
    private Label technicianLabel;
    @FXML
    private Label faultLabel;
    @FXML
    private Label diagnosisLabel;
    @FXML
    private Label notesLabel;
    @FXML
    private Label serviceChargeLabel;
    @FXML
    private Label invoiceLabel;
    @FXML
    private TableView<PartAllocation> partsTable;
    @FXML
    private TableColumn<PartAllocation, Double> unitPriceColumn;
    @FXML
    private TableColumn<PartAllocation, Double> lineTotalColumn;
    @FXML
    private Label partsTotalLabel;
    @FXML
    private Button viewInvoiceButton;

    private final RepairService repairService = new RepairService();
    private final AllocationService allocationService = new AllocationService();
    private final InvoiceService invoiceService = new InvoiceService();

    private final ObservableList<Repair> repairs = FXCollections.observableArrayList();
    private final FilteredList<Repair> filteredRepairs = new FilteredList<>(repairs);
    private final ObservableList<PartAllocation> parts = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        historyTable.setItems(filteredRepairs);
        partsTable.setItems(parts);
        DateUtil.useIsoFormat(fromDatePicker, toDatePicker);
        // The error line only takes up space when it has a message.
        filterMessageLabel.managedProperty().bind(filterMessageLabel.textProperty().isNotEmpty());
        statusColumn.setCellFactory(column -> new StatusTableCell<>());
        invoiceTotalColumn.setCellFactory(column -> new MoneyTableCell<>());
        unitPriceColumn.setCellFactory(column -> new MoneyTableCell<>());
        lineTotalColumn.setCellFactory(column -> new MoneyTableCell<>());

        statusFilterCombo.getItems().add(ALL_STATUSES);
        for (RepairStatus status : RepairStatus.values()) {
            statusFilterCombo.getItems().add(status.getDisplayName());
        }
        statusFilterCombo.setValue(ALL_STATUSES);

        // Any filter change re-applies all filters together.
        searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        statusFilterCombo.valueProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        fromDatePicker.valueProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        toDatePicker.valueProperty().addListener((obs, oldValue, newValue) -> applyFilter());

        historyTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, repair) -> showDetails(repair));
        detailsPane.disableProperty().bind(historyTable.getSelectionModel().selectedItemProperty().isNull());

        try {
            repairs.setAll(repairService.getAllRepairs());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load repair history:\n" + e.getMessage());
        }
        showDetails(null);
    }

    @FXML
    private void handleResetFilters() {
        searchField.clear();
        statusFilterCombo.setValue(ALL_STATUSES);
        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);
    }

    @FXML
    private void handleViewInvoice() {
        Repair repair = historyTable.getSelectionModel().getSelectedItem();
        try {
            Optional<Invoice> invoice = invoiceService.findInvoice(repair.getRepairId());
            if (invoice.isEmpty()) {
                AlertUtil.showInfo("No invoice", "Repair " + repair.getRepairId() + " has not been invoiced.");
                return;
            }
            InvoiceViewController.show(invoice.get(), repair,
                    invoiceService.findCustomer(repair.getCustomerId()).orElse(null), parts);
        } catch (SQLException | IOException e) {
            AlertUtil.showError("Invoice", "Could not open the invoice:\n" + e.getMessage());
        }
    }

    /** Combines keyword search, status filter and received-date range. */
    private void applyFilter() {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String statusFilter = statusFilterCombo.getValue();
        LocalDate from = fromDatePicker.getValue();
        LocalDate to = toDatePicker.getValue();

        if (from != null && to != null && from.isAfter(to)) {
            filterMessageLabel.setText("'From' date cannot be after the 'To' date.");
            filteredRepairs.setPredicate(repair -> false);
            return;
        }
        filterMessageLabel.setText("");
        filteredRepairs.setPredicate(repair ->
                repair.matchesKeyword(keyword)
                        && (statusFilter == null || statusFilter.equals(ALL_STATUSES)
                            || repair.getStatus().getDisplayName().equals(statusFilter))
                        && (from == null || !repair.getReceivedDate().isBefore(from))
                        && (to == null || !repair.getReceivedDate().isAfter(to)));
    }

    private void showDetails(Repair repair) {
        if (repair == null) {
            detailsTitleLabel.setText("Repair Details - select a repair");
            for (Label label : List.of(customerLabel, deviceLabel, technicianLabel, faultLabel, diagnosisLabel,
                    notesLabel, serviceChargeLabel, invoiceLabel, partsTotalLabel)) {
                label.setText("");
            }
            parts.clear();
            viewInvoiceButton.setDisable(true);
            return;
        }
        detailsTitleLabel.setText("Repair Details - " + repair.getRepairId() + " (" + repair.getStatus() + ")");
        customerLabel.setText(repair.getCustomerId() + " - " + repair.getCustomerName());
        deviceLabel.setText(repair.getDevice()
                + (repair.getSerialNumber() == null ? "" : ", S/N " + repair.getSerialNumber()));
        technicianLabel.setText(repair.getTechnician() + "  |  Received " + repair.getReceivedDate()
                + ", est. " + repair.getEstimatedCompletionDate());
        faultLabel.setText(repair.getReportedFault());
        diagnosisLabel.setText(valueOrDash(repair.getDiagnosis()));
        notesLabel.setText(valueOrDash(repair.getTechnicianNotes()));
        serviceChargeLabel.setText(repair.getServiceCharge() == null
                ? "Not set" : "LKR " + MoneyUtil.format(repair.getServiceCharge()));
        invoiceLabel.setText(repair.isInvoiced()
                ? repair.getInvoiceId() + "  (LKR " + MoneyUtil.format(repair.getInvoiceTotal()) + ")"
                : "Not invoiced");
        viewInvoiceButton.setDisable(!repair.isInvoiced());

        try {
            parts.setAll(allocationService.getAllocations(repair.getRepairId()));
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load allocated parts:\n" + e.getMessage());
        }
        partsTotalLabel.setText("LKR " + MoneyUtil.format(allocationService.calculatePartsTotal(parts)));
    }

    private String valueOrDash(String value) {
        return value == null ? "-" : value;
    }
}
