package com.retech.retech.dao;

import com.retech.retech.model.Repair;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Database access for the repairs table. Dates are stored as ISO text (yyyy-MM-dd).
 */
public class RepairDAO {

    // Joins the customer name and, if one exists, the invoice ID and total onto each repair.
    private static final String SELECT_REPAIRS =
            "SELECT r.*, c.full_name, i.invoice_id, i.grand_total FROM repairs r "
                    + "JOIN customers c ON c.customer_id = r.customer_id "
                    + "LEFT JOIN invoices i ON i.repair_id = r.repair_id ";

    public String nextId() throws SQLException {
        return IdGenerator.next("repairs", "repair_id", "R");
    }

    public void insert(Repair repair) throws SQLException {
        String sql = "INSERT INTO repairs (repair_id, customer_id, device_type, brand, model, serial_number, "
                + "reported_fault, received_date, estimated_completion_date, technician, estimated_charge, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, repair.getRepairId());
            ps.setString(2, repair.getCustomerId());
            ps.setString(3, repair.getDeviceType());
            ps.setString(4, repair.getBrand());
            ps.setString(5, repair.getModel());
            ps.setString(6, repair.getSerialNumber());
            ps.setString(7, repair.getReportedFault());
            ps.setString(8, repair.getReceivedDate().toString());
            ps.setString(9, repair.getEstimatedCompletionDate().toString());
            ps.setString(10, repair.getTechnician());
            ps.setDouble(11, repair.getEstimatedCharge());
            ps.setString(12, repair.getStatus().getDisplayName());
            ps.executeUpdate();
        }
    }

    /** All repairs, newest first. */
    public List<Repair> findAll() throws SQLException {
        List<Repair> repairs = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_REPAIRS + "ORDER BY r.repair_id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                repairs.add(mapRow(rs));
            }
        }
        return repairs;
    }

    public Optional<Repair> findById(String repairId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_REPAIRS + "WHERE r.repair_id = ?")) {
            ps.setString(1, repairId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public void updateDetails(String repairId, String diagnosis, Double serviceCharge, String technicianNotes)
            throws SQLException {
        String sql = "UPDATE repairs SET diagnosis = ?, service_charge = ?, technician_notes = ? WHERE repair_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, diagnosis);
            if (serviceCharge == null) {
                ps.setNull(2, Types.REAL);
            } else {
                ps.setDouble(2, serviceCharge);
            }
            ps.setString(3, technicianNotes);
            ps.setString(4, repairId);
            ps.executeUpdate();
        }
    }

    public void updateStatus(String repairId, RepairStatus status) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("UPDATE repairs SET status = ? WHERE repair_id = ?")) {
            ps.setString(1, status.getDisplayName());
            ps.setString(2, repairId);
            ps.executeUpdate();
        }
    }

    public boolean hasInvoice(String repairId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM invoices WHERE repair_id = ?")) {
            ps.setString(1, repairId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Cancels a repair in one transaction: every allocated part goes back into stock,
     * the allocations are removed and the status becomes Cancelled. If any step fails,
     * nothing is changed.
     *
     * @return the total number of part units returned to stock
     */
    public int cancelRepair(String repairId) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int restoredUnits = 0;
                String selectAllocations = "SELECT part_id, quantity FROM repair_parts WHERE repair_id = ?";
                String restoreStock = "UPDATE spare_parts SET stock_quantity = stock_quantity + ? WHERE part_id = ?";
                try (PreparedStatement select = connection.prepareStatement(selectAllocations);
                     PreparedStatement restore = connection.prepareStatement(restoreStock)) {
                    select.setString(1, repairId);
                    try (ResultSet rs = select.executeQuery()) {
                        while (rs.next()) {
                            int quantity = rs.getInt("quantity");
                            restore.setInt(1, quantity);
                            restore.setString(2, rs.getString("part_id"));
                            restore.executeUpdate();
                            restoredUnits += quantity;
                        }
                    }
                }
                try (PreparedStatement delete = connection.prepareStatement(
                        "DELETE FROM repair_parts WHERE repair_id = ?")) {
                    delete.setString(1, repairId);
                    delete.executeUpdate();
                }
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE repairs SET status = ? WHERE repair_id = ?")) {
                    update.setString(1, RepairStatus.CANCELLED.getDisplayName());
                    update.setString(2, repairId);
                    update.executeUpdate();
                }
                connection.commit();
                return restoredUnits;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private Repair mapRow(ResultSet rs) throws SQLException {
        Repair repair = new Repair(
                rs.getString("repair_id"),
                rs.getString("customer_id"),
                rs.getString("device_type"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getString("serial_number"),
                rs.getString("reported_fault"),
                LocalDate.parse(rs.getString("received_date")),
                LocalDate.parse(rs.getString("estimated_completion_date")),
                rs.getString("technician"),
                rs.getDouble("estimated_charge"));
        repair.setCustomerName(rs.getString("full_name"));
        repair.setDiagnosis(rs.getString("diagnosis"));
        double serviceCharge = rs.getDouble("service_charge");
        repair.setServiceCharge(rs.wasNull() ? null : serviceCharge);
        repair.setTechnicianNotes(rs.getString("technician_notes"));
        repair.setStatus(RepairStatus.fromDisplayName(rs.getString("status")));
        repair.setInvoiceId(rs.getString("invoice_id"));
        double invoiceTotal = rs.getDouble("grand_total");
        repair.setInvoiceTotal(rs.wasNull() ? null : invoiceTotal);
        return repair;
    }
}
