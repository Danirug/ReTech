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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Dashboard: summary cards, recent repairs and a status donut chart. The page is reloaded every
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
    private StackPane donutPane;
    @FXML
    private PieChart statusChart;
    @FXML
    private Label totalRepairsLabel;
    @FXML
    private Label noRepairsLabel;
    @FXML
    private VBox legendBox;

    private final DashboardService dashboardService = new DashboardService();

    @FXML
    private void initialize() {
        welcomeLabel.setText("Welcome back, " + Session.getCurrentUser().getFullName());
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

    /**
     * One slice per status that has at least one repair, coloured to match the status pills.
     * A white circle on top of the pie turns it into a donut, with the total in the middle.
     */
    private void showStatusChart(Map<RepairStatus, Integer> counts) {
        int total = 0;
        for (RepairStatus status : RepairStatus.values()) {
            int count = counts.getOrDefault(status, 0);
            String color = StatusTableCell.CHART_COLORS.get(status);
            if (count > 0) {
                PieChart.Data slice = new PieChart.Data(status.getDisplayName(), count);
                statusChart.getData().add(slice);
                // The slice's node is created by the chart; colour it once it exists.
                if (slice.getNode() != null) {
                    slice.getNode().setStyle("-fx-pie-color: " + color + ";");
                }
                slice.nodeProperty().addListener((obs, oldNode, node) -> node.setStyle("-fx-pie-color: " + color + ";"));
                total += count;
            }
            legendBox.getChildren().add(legendRow(status.getDisplayName(), count, color));
        }
        totalRepairsLabel.setText(String.valueOf(total));
        boolean empty = total == 0;
        donutPane.getChildren().forEach(node -> node.setVisible(!empty));
        noRepairsLabel.setVisible(empty);
    }

    /** A legend line: coloured dot, status name and count. */
    private HBox legendRow(String name, int count, String color) {
        Region dot = new Region();
        dot.getStyleClass().add("legend-dot");
        dot.setStyle("-fx-background-color: " + color + ";");
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("legend-name");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label countLabel = new Label(String.valueOf(count));
        countLabel.getStyleClass().add("legend-count");
        HBox row = new HBox(10, dot, nameLabel, spacer, countLabel);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        return row;
    }
}
