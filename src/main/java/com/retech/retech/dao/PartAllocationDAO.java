package com.retech.retech.dao;

import com.retech.retech.model.PartAllocation;
import com.retech.retech.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Database access for repair_parts (parts allocated to repairs). Allocating and removing
 * change two tables at once, so both run inside a transaction.
 */
public class PartAllocationDAO {

    public List<PartAllocation> findByRepair(String repairId) throws SQLException {
        String sql = "SELECT rp.allocation_id, rp.repair_id, rp.part_id, sp.part_name, rp.quantity, rp.unit_price "
                + "FROM repair_parts rp JOIN spare_parts sp ON sp.part_id = rp.part_id "
                + "WHERE rp.repair_id = ? ORDER BY rp.allocation_id";
        List<PartAllocation> allocations = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, repairId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    allocations.add(new PartAllocation(
                            rs.getInt("allocation_id"),
                            rs.getString("repair_id"),
                            rs.getString("part_id"),
                            rs.getString("part_name"),
                            rs.getInt("quantity"),
                            rs.getDouble("unit_price")));
                }
            }
        }
        return allocations;
    }

    /**
     * Allocates a part in one transaction: reduces stock, then records the allocation with the
     * part's current price. The stock update only succeeds if enough stock is available.
     *
     * @return false (and changes nothing) if there is not enough stock
     */
    public boolean allocate(String repairId, String partId, int quantity) throws SQLException {
        String reduceStock = "UPDATE spare_parts SET stock_quantity = stock_quantity - ? "
                + "WHERE part_id = ? AND stock_quantity >= ?";
        String insert = "INSERT INTO repair_parts (repair_id, part_id, quantity, unit_price) "
                + "SELECT ?, part_id, ?, unit_price FROM spare_parts WHERE part_id = ?";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement ps = connection.prepareStatement(reduceStock)) {
                    ps.setInt(1, quantity);
                    ps.setString(2, partId);
                    ps.setInt(3, quantity);
                    if (ps.executeUpdate() == 0) { // no row updated = not enough stock
                        connection.rollback();
                        return false;
                    }
                }
                try (PreparedStatement ps = connection.prepareStatement(insert)) {
                    ps.setString(1, repairId);
                    ps.setInt(2, quantity);
                    ps.setString(3, partId);
                    ps.executeUpdate();
                }
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /** Removes an allocation in one transaction and returns its quantity to stock. */
    public void remove(PartAllocation allocation) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement ps = connection.prepareStatement(
                        "UPDATE spare_parts SET stock_quantity = stock_quantity + ? WHERE part_id = ?")) {
                    ps.setInt(1, allocation.getQuantity());
                    ps.setString(2, allocation.getPartId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = connection.prepareStatement(
                        "DELETE FROM repair_parts WHERE allocation_id = ?")) {
                    ps.setInt(1, allocation.getAllocationId());
                    ps.executeUpdate();
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}
