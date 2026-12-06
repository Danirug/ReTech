package com.retech.retech.controller;

import com.retech.retech.util.AlertUtil;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;

/**
 * Shared behaviour for pages with a form, a searchable TableView and Add/Update/Delete/Clear buttons.
 * Subclasses supply the page-specific parts by implementing the abstract methods.
 *
 * @param <T> the model class shown in the table, e.g. Customer or SparePart
 */
public abstract class CrudController<T> {

    // All records from the database; the table shows a filtered view of this list.
    protected final ObservableList<T> items = FXCollections.observableArrayList();
    private final FilteredList<T> filteredItems = new FilteredList<>(items);

    private TableView<T> table;
    protected BooleanBinding noSelection;

    /** Loads every record from the database. */
    protected abstract List<T> loadItems() throws SQLException;

    /** @param keyword the search text, already trimmed and lower-case */
    protected abstract boolean matchesSearch(T item, String keyword);

    /** Copies the selected record into the form fields. */
    protected abstract void fillForm(T item);

    /** Empties the form fields. */
    protected abstract void clearFields();

    /**
     * Wires up the table, live search and button enabling. Call from the subclass's initialize().
     *
     * @param selectionButtons buttons that need a selected row (Update, Delete, ...)
     */
    protected void setupTable(TableView<T> table, TextField searchField, Button addButton, Button... selectionButtons) {
        this.table = table;
        table.setItems(filteredItems);

        // Re-filter the table every time the search text changes.
        searchField.textProperty().addListener((obs, oldText, text) ->
                filteredItems.setPredicate(item ->
                        text == null || text.isBlank() || matchesSearch(item, text.trim().toLowerCase())));

        // Selecting a row copies it into the form for editing.
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                fillForm(selected);
            } else {
                clearFields();
            }
        });

        // Add is for new records only; the other buttons need a selected row.
        noSelection = table.getSelectionModel().selectedItemProperty().isNull();
        addButton.disableProperty().bind(noSelection.not());
        for (Button button : selectionButtons) {
            button.disableProperty().bind(noSelection);
        }

        refresh();
    }

    protected T getSelected() {
        return table.getSelectionModel().getSelectedItem();
    }

    /** Reloads the records so the table reflects what is saved in the database. */
    protected void refresh() {
        try {
            items.setAll(loadItems());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not load records:\n" + e.getMessage());
        }
    }

    @FXML
    protected void handleClear() {
        table.getSelectionModel().clearSelection();
        clearFields();
    }
}
