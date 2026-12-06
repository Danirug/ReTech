package com.retech.retech.dao;

import com.retech.retech.util.DBConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Generates the next sequential ID for a table, e.g. C0001, C0002 for customers.
 * Finds the highest number currently in the table and adds one, so a new ID never clashes with an
 * existing row (the PRIMARY KEY also guarantees this). If the newest row is deleted its number can be
 * issued again, which is safe because only records with no linked history can be deleted.
 */
public final class IdGenerator {

    private IdGenerator() {
    }

    /** Table and column names come from DAO constants, never from user input. */
    public static String next(String table, String idColumn, String prefix) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTR(" + idColumn + ", " + (prefix.length() + 1) + ") AS INTEGER)) FROM " + table;
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            int highest = rs.next() ? rs.getInt(1) : 0; // MAX of an empty table is NULL, read as 0
            return prefix + String.format("%04d", highest + 1);
        }
    }
}
