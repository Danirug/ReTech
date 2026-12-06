package com.retech.retech.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens connections to the SQLite database file (retech.db in the working directory).
 * Callers open a connection per operation and close it with try-with-resources.
 */
public final class DBConnection {

    private static final String URL = "jdbc:sqlite:retech.db";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(URL);
        // SQLite ignores foreign keys unless this is switched on for each connection.
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }
}
