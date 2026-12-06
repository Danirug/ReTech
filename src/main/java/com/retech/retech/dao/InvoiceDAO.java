package com.retech.retech.dao;

import com.retech.retech.model.Invoice;
import com.retech.retech.model.PaymentMethod;
import com.retech.retech.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Database access for the invoices table.
 */
public class InvoiceDAO {

    public static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String nextId() throws SQLException {
        return IdGenerator.next("invoices", "invoice_id", "INV");
    }

    public Optional<Invoice> findByRepair(String repairId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM invoices WHERE repair_id = ?")) {
            ps.setString(1, repairId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Invoice(
                        rs.getString("invoice_id"),
                        rs.getString("repair_id"),
                        rs.getDouble("parts_total"),
                        rs.getDouble("service_charge"),
                        rs.getDouble("grand_total"),
                        PaymentMethod.fromDisplayName(rs.getString("payment_method")),
                        rs.getDouble("amount_paid"),
                        rs.getDouble("change_given"),
                        LocalDateTime.parse(rs.getString("paid_at"), TIMESTAMP)));
            }
        }
    }

    /**
     * Saves the invoice/payment in one transaction. If the repair had no final service charge yet,
     * the charge used on the invoice is also saved on the repair. Either both are saved or neither.
     */
    public void save(Invoice invoice, boolean updateRepairServiceCharge) throws SQLException {
        String insert = "INSERT INTO invoices (invoice_id, repair_id, parts_total, service_charge, grand_total, "
                + "payment_method, amount_paid, change_given, paid_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement ps = connection.prepareStatement(insert)) {
                    ps.setString(1, invoice.getInvoiceId());
                    ps.setString(2, invoice.getRepairId());
                    ps.setDouble(3, invoice.getPartsTotal());
                    ps.setDouble(4, invoice.getServiceCharge());
                    ps.setDouble(5, invoice.getGrandTotal());
                    ps.setString(6, invoice.getPaymentMethod().getDisplayName());
                    ps.setDouble(7, invoice.getAmountPaid());
                    ps.setDouble(8, invoice.getChangeGiven());
                    ps.setString(9, invoice.getPaidAt().format(TIMESTAMP));
                    ps.executeUpdate();
                }
                if (updateRepairServiceCharge) {
                    try (PreparedStatement ps = connection.prepareStatement(
                            "UPDATE repairs SET service_charge = ? WHERE repair_id = ?")) {
                        ps.setDouble(1, invoice.getServiceCharge());
                        ps.setString(2, invoice.getRepairId());
                        ps.executeUpdate();
                    }
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}
