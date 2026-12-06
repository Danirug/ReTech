package com.retech.retech.controller;

import com.retech.retech.model.RepairStatus;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.TableCell;

import java.util.Map;

/**
 * Table cell that shows a repair status as a coloured pill (colours are in style.css).
 * Reused by every table that has a status column.
 *
 * @param <S> the row type of the table
 */
public class StatusTableCell<S> extends TableCell<S, RepairStatus> {

    /** Chart colours for each status, matching the pill colours in style.css. */
    public static final Map<RepairStatus, String> CHART_COLORS = Map.of(
            RepairStatus.RECEIVED, "#2e90fa",
            RepairStatus.DIAGNOSING, "#f79009",
            RepairStatus.IN_PROGRESS, "#7a5af8",
            RepairStatus.READY_FOR_COLLECTION, "#12b76a",
            RepairStatus.COLLECTED, "#98a2b3",
            RepairStatus.CANCELLED, "#f04438");

    private final Label pill = new Label();

    @Override
    protected void updateItem(RepairStatus status, boolean empty) {
        super.updateItem(status, empty);
        setText(null);
        if (empty || status == null) {
            setGraphic(null);
        } else {
            applyStatusStyle(pill, status);
            setGraphic(pill);
        }
    }

    /** Turns a label into a status pill, e.g. "In Progress" with classes "badge status-in-progress". */
    public static void applyStatusStyle(Labeled node, RepairStatus status) {
        node.getStyleClass().removeIf(styleClass -> styleClass.startsWith("status-"));
        if (!node.getStyleClass().contains("badge")) {
            node.getStyleClass().add("badge");
        }
        node.setText(status.getDisplayName());
        node.getStyleClass().add("status-" + status.name().toLowerCase().replace('_', '-'));
    }
}
