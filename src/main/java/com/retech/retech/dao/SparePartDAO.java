package com.retech.retech.dao;

import com.retech.retech.model.SparePart;
import com.retech.retech.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Database access for the spare_parts table.
 */
public class SparePartDAO {

    private static final String SELECT_COLUMNS =
            "SELECT part_id, part_name, category, compatible_device, unit_price, stock_quantity, reorder_level FROM spare_parts";

    public String nextId() throws SQLException {
        return IdGenerator.next("spare_parts", "part_id", "P");
    }

    public List<SparePart> findAll() throws SQLException {
        List<SparePart> parts = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_COLUMNS + " ORDER BY part_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                parts.add(mapRow(rs));
            }
        }
        return parts;
    }

    public Optional<SparePart> findById(String partId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_COLUMNS + " WHERE part_id = ?")) {
            ps.setString(1, partId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public void insert(SparePart part) throws SQLException {
        String sql = "INSERT INTO spare_parts (part_id, part_name, category, compatible_device, unit_price, "
                + "stock_quantity, reorder_level) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, part.getPartId());
            ps.setString(2, part.getPartName());
            ps.setString(3, part.getCategory());
            ps.setString(4, part.getCompatibleDevice());
            ps.setDouble(5, part.getUnitPrice());
            ps.setInt(6, part.getStockQuantity());
            ps.setInt(7, part.getReorderLevel());
            ps.executeUpdate();
        }
    }

    /** Updates the part details. Stock is not changed here; it only changes through restock and allocation. */
    public void update(SparePart part) throws SQLException {
        String sql = "UPDATE spare_parts SET part_name = ?, category = ?, compatible_device = ?, unit_price = ?, "
                + "reorder_level = ? WHERE part_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, part.getPartName());
            ps.setString(2, part.getCategory());
            ps.setString(3, part.getCompatibleDevice());
            ps.setDouble(4, part.getUnitPrice());
            ps.setInt(5, part.getReorderLevel());
            ps.setString(6, part.getPartId());
            ps.executeUpdate();
        }
    }

    public void restock(String partId, int quantity) throws SQLException {
        String sql = "UPDATE spare_parts SET stock_quantity = stock_quantity + ? WHERE part_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setString(2, partId);
            ps.executeUpdate();
        }
    }

    public void delete(String partId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM spare_parts WHERE part_id = ?")) {
            ps.setString(1, partId);
            ps.executeUpdate();
        }
    }

    public boolean isUsedInRepairs(String partId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM repair_parts WHERE part_id = ?")) {
            ps.setString(1, partId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private SparePart mapRow(ResultSet rs) throws SQLException {
        return new SparePart(
                rs.getString("part_id"),
                rs.getString("part_name"),
                rs.getString("category"),
                rs.getString("compatible_device"),
                rs.getDouble("unit_price"),
                rs.getInt("stock_quantity"),
                rs.getInt("reorder_level"));
    }
}
