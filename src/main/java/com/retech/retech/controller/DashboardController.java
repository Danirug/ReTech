package com.retech.retech.controller;

import com.retech.retech.model.DashboardStats;
import com.retech.retech.model.Repair;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.service.DashboardService;
import com.retech.retech.service.ValidationException;
import com.retech.retech.util.AlertUtil;
import com.retech.retech.util.MoneyUtil;
import com.retech.retech.util.Session;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Dashboard: summary cards, recent repairs and a status pie chart. The page is reloaded every
 * time it is opened from the sidebar, so the figures always reflect the saved records.
 */
public class DashboardController {

    @FXML
    private Label welcomeLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private Label totalCustomersLabel;
    @FXML
    private Label activeRepairsLabel;
    @FXML
    private Label readyLabel;
    @FXML
    private Label lowStockLabel;
    @FXML
    private VBox lowStockCard;
    @FXML
    private Label todayRevenueLabel;
    @FXML
    private TableView<Repair> recentTable;
    @FXML
    private TableColumn<Repair, RepairStatus> recentStatusColumn;
    @FXML
    private PieChart statusChart;
    @FXML
    private Label noRepairsLabel;

    private final DashboardService dashboardService = new DashboardService();

    @FXML
    private void initialize() {
        welcomeLabel.setText("Welcome, " + Session.getCurrentUser().getFullName());
        dateLabel.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        recentStatusColumn.setCellFactory(column -> new StatusTableCell<>());

        try {
            showStats(dashboardService.getStats());
            recentTable.setItems(FXCollections.observableArrayList(dashboardService.getRecentRepairs()));
            showStatusChart(dashboardService.getStatusSummary());
        } catch (SQLException | ValidationException e) {
            AlertUtil.showError("Database error", "Could not load the dashboard:\n" + e.getMessage());
        }
    }

    private void showStats(DashboardStats stats) {
        totalCustomersLabel.setText(String.valueOf(stats.totalCustomers()));
        activeRepairsLabel.setText(String.valueOf(stats.activeRepairs()));
        readyLabel.setText(String.valueOf(stats.readyForCollection()));
        lowStockLabel.setText(String.valueOf(stats.lowStockParts()));
        todayRevenueLabel.setText("LKR " + MoneyUtil.format(stats.todayRevenue()));
        // Highlight the low-stock card when something needs reordering.
        if (stats.lowStockParts() > 0) {
            lowStockCard.getStyleClass().add("stat-card-warning");
        }
    }

    /** One slice per status that has at least one repair, labelled e.g. "In Progress (3)". */
    private void showStatusChart(Map<RepairStatus, Integer> counts) {
        int total = 0;
        for (Map.Entry<RepairStatus, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > 0) {
                statusChart.getData().add(new PieChart.Data(
                        entry.getKey().getDisplayName() + " (" + entry.getValue() + ")", entry.getValue()));
                total += entry.getValue();
            }
        }
        boolean empty = total == 0;
        statusChart.setVisible(!empty);
        noRepairsLabel.setVisible(empty);
    }
}
