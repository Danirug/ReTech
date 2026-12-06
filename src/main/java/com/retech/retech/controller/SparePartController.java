package com.retech.retech.controller;

import com.retech.retech.model.SparePart;
import com.retech.retech.service.SparePartService;
import com.retech.retech.service.ValidationException;
import com.retech.retech.util.AlertUtil;
import com.retech.retech.util.MoneyUtil;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;

public class SparePartController extends CrudController<SparePart> {

    private static final PseudoClass LOW_STOCK = PseudoClass.getPseudoClass("low-stock");

    @FXML
    private TextField partIdField;
    @FXML
    private TextField partNameField;
    @FXML
    private ComboBox<String> categoryCombo;
    @FXML
    private TextField compatibleDeviceField;
    @FXML
    private TextField unitPriceField;
    @FXML
    private TextField stockQuantityField;
    @FXML
    private TextField reorderLevelField;
    @FXML
    private TextField restockQuantityField;
    @FXML
    private TextField searchField;
    @FXML
    private Button addButton;
    @FXML
    private Button updateButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button restockButton;
    @FXML
    private TableView<SparePart> partTable;
    @FXML
    private TableColumn<SparePart, Double> unitPriceColumn;
    @FXML
    private TableColumn<SparePart, String> stockStatusColumn;

    private final SparePartService sparePartService = new SparePartService();

    @FXML
    private void initialize() {
        categoryCombo.getItems().setAll(SparePart.CATEGORIES);

        // Show prices as "1,500.00" instead of "1500.0".
        unitPriceColumn.setCellFactory(column -> new MoneyTableCell<>());

        // Show "Low Stock" / "In Stock" as a coloured pill.
        stockStatusColumn.setCellFactory(column -> new TableCell<>() {
            private final Label pill = new Label();

            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                setText(null);
                if (empty || status == null) {
                    setGraphic(null);
                } else {
                    pill.setText(status);
                    pill.getStyleClass().setAll("label", "badge", "Low Stock".equals(status) ? "pill-danger" : "pill-success");
                    setGraphic(pill);
                }
            }
        });

        // Tint low-stock rows (style defined in style.css).
        partTable.setRowFactory(table -> new TableRow<>() {
            @Override
            protected void updateItem(SparePart part, boolean empty) {
                super.updateItem(part, empty);
                pseudoClassStateChanged(LOW_STOCK, !empty && part != null && part.isLowStock());
            }
        });

        setupTable(partTable, searchField, addButton, updateButton, deleteButton, restockButton);

        // Stock is only typed in when adding a part; afterwards it changes through Restock.
        stockQuantityField.disableProperty().bind(noSelection.not());
    }

    @FXML
    private void handleAdd() {
        try {
            SparePart part = sparePartService.addPart(partNameField.getText(), categoryCombo.getValue(),
                    compatibleDeviceField.getText(), unitPriceField.getText(),
                    stockQuantityField.getText(), reorderLevelField.getText());
            AlertUtil.showInfo("Part added", "Part " + part.getPartId() + " was added successfully.");
            handleClear();
            refresh();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Invalid input", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not add part:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        SparePart selected = getSelected();
        try {
            sparePartService.updatePart(selected, partNameField.getText(), categoryCombo.getValue(),
                    compatibleDeviceField.getText(), unitPriceField.getText(), reorderLevelField.getText());
            AlertUtil.showInfo("Part updated", "Part " + selected.getPartId() + " was updated successfully.");
            handleClear();
            refresh();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Invalid input", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not update part:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleRestock() {
        SparePart selected = getSelected();
        try {
            int added = sparePartService.restock(selected.getPartId(), restockQuantityField.getText());
            AlertUtil.showInfo("Part restocked", "Added " + added + " to " + selected.getPartId()
                    + ". New stock: " + (selected.getStockQuantity() + added) + ".");
            handleClear();
            refresh();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Invalid input", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not restock part:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        SparePart selected = getSelected();
        if (!AlertUtil.confirm("Delete part", "Delete part " + selected + "?\nThis cannot be undone.")) {
            return;
        }
        try {
            sparePartService.deletePart(selected.getPartId());
            AlertUtil.showInfo("Part deleted", "Part " + selected.getPartId() + " was deleted.");
            handleClear();
            refresh();
        } catch (ValidationException e) {
            AlertUtil.showWarning("Cannot delete", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not delete part:\n" + e.getMessage());
        }
    }

    @Override
    protected List<SparePart> loadItems() throws SQLException {
        return sparePartService.getAllParts();
    }

    /** Matches on part ID, name, category or compatible device. */
    @Override
    protected boolean matchesSearch(SparePart part, String keyword) {
        return part.getPartId().toLowerCase().contains(keyword)
                || part.getPartName().toLowerCase().contains(keyword)
                || part.getCategory().toLowerCase().contains(keyword)
                || part.getCompatibleDevice().toLowerCase().contains(keyword);
    }

    @Override
    protected void fillForm(SparePart part) {
        partIdField.setText(part.getPartId());
        partNameField.setText(part.getPartName());
        categoryCombo.setValue(part.getCategory());
        compatibleDeviceField.setText(part.getCompatibleDevice());
        unitPriceField.setText(MoneyUtil.plain(part.getUnitPrice()));
        stockQuantityField.setText(String.valueOf(part.getStockQuantity()));
        reorderLevelField.setText(String.valueOf(part.getReorderLevel()));
        restockQuantityField.clear();
    }

    @Override
    protected void clearFields() {
        partIdField.clear();
        partNameField.clear();
        categoryCombo.setValue(null);
        compatibleDeviceField.clear();
        unitPriceField.clear();
        stockQuantityField.clear();
        reorderLevelField.clear();
        restockQuantityField.clear();
    }
}
