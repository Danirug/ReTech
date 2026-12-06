package com.retech.retech.controller;

import com.retech.retech.model.CompletedRepair;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.model.RevenueSummary;
import com.retech.retech.model.SparePart;
import com.retech.retech.service.ReportService;
import com.retech.retech.service.ValidationException;
import com.retech.retech.util.AlertUtil;
import com.retech.retech.util.DateUtil;
import com.retech.retech.util.MoneyUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReportsController {

    @FXML
    private DatePicker fromDatePicker;
    @FXML
    private DatePicker toDatePicker;
    @FXML
    private Label periodLabel;

    // Revenue summary cards
    @FXML
    private Label paidRepairsLabel;
    @FXML
    private Label totalRevenueLabel;
    @FXML
    private Label partsServiceLabel;
    @FXML
    private Label cashCardLabel;

    // Completed repairs table
    @FXML
    private TableView<CompletedRepair> completedTable;
    @FXML
    private TableColumn<CompletedRepair, RepairStatus> completedStatusColumn;
    @FXML
    private TableColumn<CompletedRepair, Double> partsTotalColumn;
    @FXML
    private TableColumn<CompletedRepair, Double> serviceChargeColumn;
    @FXML
    private TableColumn<CompletedRepair, Double> grandTotalColumn;

    // Horizontal bar chart: statuses on the vertical axis, counts on the horizontal axis
    @FXML
    private BarChart<Number, String> statusChart;
    @FXML
    private NumberAxis countAxis;

    // Low stock
    @FXML
    private TableView<SparePart> lowStockTable;
    @FXML
    private TableColumn<SparePart, Double> lowStockPriceColumn;
    @FXML
    private Label lowStockCountLabel;

    private final ReportService reportService = new ReportService();
    private final ObservableList<CompletedRepair> completed = FXCollections.observableArrayList();
    private final ObservableList<SparePart> lowStock = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        completedTable.setItems(completed);
        lowStockTable.setItems(lowStock);
        completedStatusColumn.setCellFactory(column -> new StatusTableCell<>());
        partsTotalColumn.setCellFactory(column -> new MoneyTableCell<>());
        serviceChargeColumn.setCellFactory(column -> new MoneyTableCell<>());
        grandTotalColumn.setCellFactory(column -> new MoneyTableCell<>());
        lowStockPriceColumn.setCellFactory(column -> new MoneyTableCell<>());
        DateUtil.useIsoFormat(fromDatePicker, toDatePicker);

        // Default period: from the first day of this month until today.
        LocalDate today = LocalDate.now();
        fromDatePicker.setValue(today.withDayOfMonth(1));
        toDatePicker.setValue(today);
        handleGenerate();
    }

    @FXML
    private void handleGenerate() {
        LocalDate from = fromDatePicker.getValue();
        LocalDate to = toDatePicker.getValue();
        try {
            List<CompletedRepair> rows = reportService.getCompletedRepairs(from, to);
            completed.setAll(rows);
            showSummary(reportService.summarize(rows));
            showStatusChart(reportService.countRepairsByStatus(from, to));
            lowStock.setAll(reportService.getLowStockParts());
            lowStockCountLabel.setText(lowStock.size() + " part(s) at or below their reorder level");
            periodLabel.setText(from + "  to  " + to);
        } catch (ValidationException e) {
            AlertUtil.showWarning("Invalid date range", e.getMessage());
        } catch (SQLException e) {
            AlertUtil.showError("Database error", "Could not generate the report:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleThisMonth() {
        LocalDate today = LocalDate.now();
        fromDatePicker.setValue(today.withDayOfMonth(1));
        toDatePicker.setValue(today);
        handleGenerate();
    }

    @FXML
    private void handleToday() {
        fromDatePicker.setValue(LocalDate.now());
        toDatePicker.setValue(LocalDate.now());
        handleGenerate();
    }

    private void showSummary(RevenueSummary summary) {
        paidRepairsLabel.setText(String.valueOf(summary.paidRepairs()));
        totalRevenueLabel.setText("LKR " + MoneyUtil.format(summary.totalRevenue()));
        partsServiceLabel.setText("Parts  LKR " + MoneyUtil.format(summary.partsRevenue())
                + "\nService  LKR " + MoneyUtil.format(summary.serviceRevenue()));
        cashCardLabel.setText("Cash  LKR " + MoneyUtil.format(summary.cashRevenue())
                + "\nCard  LKR " + MoneyUtil.format(summary.cardRevenue()));
    }

    /**
     * One horizontal bar per status, coloured to match the status pills. Statuses are added in
     * reverse so the workflow reads top-to-bottom (Received at the top).
     */
    private void showStatusChart(Map<RepairStatus, Integer> counts) {
        XYChart.Series<Number, String> series = new XYChart.Series<>();
        List<RepairStatus> statuses = new ArrayList<>(List.of(RepairStatus.values()));
        java.util.Collections.reverse(statuses);
        int max = 0;
        for (RepairStatus status : statuses) {
            int count = counts.getOrDefault(status, 0);
            XYChart.Data<Number, String> bar = new XYChart.Data<>(count, status.getDisplayName());
            String color = StatusTableCell.CHART_COLORS.get(status);
            bar.nodeProperty().addListener((obs, oldNode, node) -> node.setStyle("-fx-bar-fill: " + color + ";"));
            series.getData().add(bar);
            max = Math.max(max, count);
        }
        // Whole-number ticks, because these are counts.
        countAxis.setAutoRanging(false);
        countAxis.setLowerBound(0);
        countAxis.setUpperBound(Math.max(5, max + 1));
        countAxis.setTickUnit(Math.max(1, Math.ceil((max + 1) / 8.0)));
        statusChart.getData().setAll(List.of(series));
    }
}
