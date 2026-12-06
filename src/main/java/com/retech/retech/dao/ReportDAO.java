package com.retech.retech.dao;

import com.retech.retech.model.CompletedRepair;
import com.retech.retech.model.PaymentMethod;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Read-only queries for the Reports page.
 */
public class ReportDAO {

    /** Repairs whose invoice was paid between the two dates (inclusive). */
    public List<CompletedRepair> findPaidBetween(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT i.invoice_id, i.repair_id, c.full_name, r.brand, r.model, r.device_type, i.paid_at, "
                + "r.status, i.payment_method, i.parts_total, i.service_charge, i.grand_total "
                + "FROM invoices i "
                + "JOIN repairs r ON r.repair_id = i.repair_id "
                + "JOIN customers c ON c.customer_id = r.customer_id "
                + "WHERE date(i.paid_at) BETWEEN ? AND ? "
                + "ORDER BY i.paid_at";
        List<CompletedRepair> rows = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, from.toString());
            ps.setString(2, to.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new CompletedRepair(
                            rs.getString("invoice_id"),
                            rs.getString("repair_id"),
                            rs.getString("full_name"),
                            rs.getString("brand") + " " + rs.getString("model") + " (" + rs.getString("device_type") + ")",
                            LocalDate.parse(rs.getString("paid_at").substring(0, 10)),
                            RepairStatus.fromDisplayName(rs.getString("status")),
                            PaymentMethod.fromDisplayName(rs.getString("payment_method")),
                            rs.getDouble("parts_total"),
                            rs.getDouble("service_charge"),
                            rs.getDouble("grand_total")));
                }
            }
        }
        return rows;
    }

    /**
     * Number of repairs in each status, for repairs received between the two dates.
     * Every status is included (with 0 if there are none) so the chart always shows all six.
     */
    public Map<RepairStatus, Integer> countByStatus(LocalDate from, LocalDate to) throws SQLException {
        Map<RepairStatus, Integer> counts = new LinkedHashMap<>();
        for (RepairStatus status : RepairStatus.values()) {
            counts.put(status, 0);
        }
        String sql = "SELECT status, COUNT(*) AS total FROM repairs WHERE received_date BETWEEN ? AND ? GROUP BY status";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, from.toString());
            ps.setString(2, to.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    counts.put(RepairStatus.fromDisplayName(rs.getString("status")), rs.getInt("total"));
                }
            }
        }
        return counts;
    }
}
