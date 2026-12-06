package com.retech.retech.controller;

import com.retech.retech.model.PartAllocation;
import com.retech.retech.model.Repair;
import com.retech.retech.model.SparePart;
import com.retech.retech.service.AllocationService;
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

import java.sql.SQLException;

public class PartsAllocationController {

    @FXML
    private ComboBox<Repair> repairCombo;
    @FXML
    private Label repairInfoLabel;
    @FXML
    private VBox partSection;
    @FXML
    private ComboBox<SparePart> partCombo;
    @FXML
    private Label availableStockLabel;
    @FXML
    private Label unitPriceLabel;
    @FXML
    private TextField quantityField;
    @FXML
    private Label lineTotalPreviewLabel;
    @FXML
    private TableView<PartAllocation> allocationTable;
    @FXML
    private TableColumn<PartAllocation, Double> unitPriceColumn;
    @FXML
    private TableColumn<PartAllocation, Double> lineTotalColumn;
    @FXML
    private Button removeButton;
    @FXML
    private Label totalCostLabel;

    private final AllocationService allocationService = new AllocationService();
    private final ObservableList<PartAllocation> allocations = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        allocationTable.setItems(allocations);
        unitPriceColumn.setCellFactory(column -> new MoneyTableCell<>());
        lineTotalColumn.setCellFactory(column -> new MoneyTableCell<>());

        repairCombo.valueProperty().addListener((obs, oldValue, repair) -> showRepair(repair));
        partCombo.valueProperty().addListener((obs, oldValue, part) -> updatePartInfo());
        quantityField.textProperty().addListener((obs, oldValue, text) -> updatePartInfo());

        // Parts can only be added once a repair is chosen; Remove needs a selected row.
        partSection.disableProperty().bind(repairCombo.valueProperty().isNull());
        removeButton.disableProperty().bind(allocationTable.getSelectionModel().selectedItemProperty().isNull());

        loadRepairs();
        loadParts();
        showRepair(null);
    }

    @FXML
    private void handleAllocate() {
        Repair repair = repairCombo.getValue();
        SparePart part = partCombo.getValue();
        try {
            int quantity = allocationService.validateAllocation(repair, part, quantityField.getText());
            if (!AlertUtil.confirm("Confirm allocation", "Allocate " + quantity + " x " + part.getPartName()
                    + " to repair " + repair.getRepairId() + "?\n"
                    + "Line total: LKR " + MoneyUtil.format(quantity * part.getUnitPrice()) + "\n"
                    + "Stock will be reduced from " + part.getStockQuantity() + " to "
                    + (part.getStockQuantity() - quantity) + ".")) {
                return;
            }
            allocationService.allocatePart(repair, part, quantity);
            AlertUtil.showInfo("Part allocated", quantity + " x " + part.getPartName()
                    + " allocated to repair " + repair.getRepairId() + ".");
            quantityField.clear();
            loadParts();
            loadAllocations(repair);
        } catch (ValidationException e) {
            AlertUtil.showWarning("Allocation rejected", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not allocate part:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleRemove() {
        PartAllocation selected = allocationTable.getSelectionModel().getSelectedItem();
        if (!AlertUtil.confirm("Remove part", "Remove " + selected.getQuantity() + " x " + selected.getPartName()
                + " from repair " + selected.getRepairId() + "?\nThe quantity will be returned to stock.")) {
            return;
        }
        try {
            allocationService.removeAllocation(selected);
            AlertUtil.showInfo("Part removed", selected.getQuantity() + " x " + selected.getPartName()
                    + " returned to stock.");
            loadParts();
            loadAllocations(repairCombo.getValue());
        } catch (ValidationException e) {
            AlertUtil.showWarning("Removal rejected", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not remove part:\n" + e.getMessage());
        }
    }

    private void showRepair(Repair repair) {
        if (repair == null) {
            repairInfoLabel.setText("Select a repair to see and allocate its parts.");
        } else {
            repairInfoLabel.setText("Customer: " + repair.getCustomerName() + "\n"
                    + "Device: " + repair.getDevice() + "\n"
                    + "Status: " + repair.getStatus());
        }
        loadAllocations(repair);
    }

    private void loadRepairs() {
        try {
            repairCombo.getItems().setAll(allocationService.getActiveRepairs());
            if (repairCombo.getItems().isEmpty()) {
                repairCombo.setPromptText("No active repairs");
            }
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load repairs:\n" + e.getMessage());
        }
    }

    /** Reloads parts (stock may have changed) and keeps the same part selected if it is still available. */
    private void loadParts() {
        String selectedId = partCombo.getValue() == null ? null : partCombo.getValue().getPartId();
        try {
            partCombo.getItems().setAll(allocationService.getAvailableParts());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load spare parts:\n" + e.getMessage());
            return;
        }
        partCombo.setValue(null);
        for (SparePart part : partCombo.getItems()) {
            if (part.getPartId().equals(selectedId)) {
                partCombo.setValue(part);
            }
        }
        updatePartInfo();
    }

    private void loadAllocations(Repair repair) {
        try {
            if (repair == null) {
                allocations.clear();
            } else {
                allocations.setAll(allocationService.getAllocations(repair.getRepairId()));
            }
            totalCostLabel.setText("LKR " + MoneyUtil.format(allocationService.calculatePartsTotal(allocations)));
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load allocated parts:\n" + e.getMessage());
        }
    }

    /** Shows stock and price for the chosen part and a live preview of the line total. */
    private void updatePartInfo() {
        SparePart part = partCombo.getValue();
        if (part == null) {
            availableStockLabel.setText("-");
            unitPriceLabel.setText("-");
            lineTotalPreviewLabel.setText("-");
            return;
        }
        availableStockLabel.setText(String.valueOf(part.getStockQuantity()));
        unitPriceLabel.setText("LKR " + MoneyUtil.format(part.getUnitPrice()));
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity <= 0) {
                lineTotalPreviewLabel.setText("Quantity must be greater than zero");
            } else if (quantity > part.getStockQuantity()) {
                lineTotalPreviewLabel.setText("Only " + part.getStockQuantity() + " in stock");
            } else {
                lineTotalPreviewLabel.setText("LKR " + MoneyUtil.format(quantity * part.getUnitPrice()));
            }
        } catch (NumberFormatException e) {
            lineTotalPreviewLabel.setText("-");
        }
    }
}
