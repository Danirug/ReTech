package com.retech.retech.dao;

import com.retech.retech.model.Repair;
import com.retech.retech.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Database access for the repairs table. Dates are stored as ISO text (yyyy-MM-dd).
 */
public class RepairDAO {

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
}
