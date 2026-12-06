package com.retech.retech.controller;

import com.retech.retech.model.RepairStatus;
import javafx.scene.control.Labeled;
import javafx.scene.control.TableCell;

/**
 * Table cell that shows a repair status as a coloured badge (colours are in style.css).
 * Reused by every table that has a status column.
 *
 * @param <S> the row type of the table
 */
public class StatusTableCell<S> extends TableCell<S, RepairStatus> {

    @Override
    protected void updateItem(RepairStatus status, boolean empty) {
        super.updateItem(status, empty);
        if (empty || status == null) {
            setText(null);
            getStyleClass().removeIf(styleClass -> styleClass.startsWith("status-"));
        } else {
            applyStatusStyle(this, status);
        }
    }

    /** Sets the text and colour class for a status, e.g. "status-in-progress". Also used for labels. */
    public static void applyStatusStyle(Labeled node, RepairStatus status) {
        node.getStyleClass().removeIf(styleClass -> styleClass.startsWith("status-"));
        node.setText(status.getDisplayName());
        node.getStyleClass().add("status-" + status.name().toLowerCase().replace('_', '-'));
    }
}
