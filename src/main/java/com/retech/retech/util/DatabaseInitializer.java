package com.retech.retech.util;

import com.retech.retech.dao.UserDAO;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates the database tables from schema.sql and seeds the demo login on first run.
 */
public final class DatabaseInitializer {

    private static final String SCHEMA = "/com/retech/retech/db/schema.sql";
    private static final String DEMO_USERNAME = "admin";
    private static final String DEMO_PASSWORD = "admin123";

    private DatabaseInitializer() {
    }

    public static void initialize() throws SQLException, IOException {
        runSchema();
        seedDemoUser();
    }

    private static void runSchema() throws SQLException, IOException {
        String sql = readSchema();
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            try {
                // JDBC runs one statement at a time, so split the script on ';'.
                for (String part : sql.split(";")) {
                    if (!part.isBlank()) {
                        statement.execute(part);
                    }
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private static String readSchema() throws IOException {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(SCHEMA)) {
            if (in == null) {
                throw new IOException("Missing resource " + SCHEMA);
            }
            StringBuilder sql = new StringBuilder();
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (!line.trim().startsWith("--")) {
                    sql.append(line).append('\n');
                }
            }
            return sql.toString();
        }
    }

    private static void seedDemoUser() throws SQLException {
        UserDAO userDAO = new UserDAO();
        if (userDAO.findByUsername(DEMO_USERNAME).isEmpty()) {
            userDAO.insert(DEMO_USERNAME, PasswordUtil.hash(DEMO_PASSWORD), "Demo Administrator");
        }
    }
}
