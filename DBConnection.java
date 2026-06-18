package com.triagesystem.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central place for obtaining a JDBC connection.
 * Reads connection details from db.properties on the classpath,
 * with sane defaults if the file is missing.
 */
public class DBConnection {

    private static final String DEFAULT_URL =
        "jdbc:mysql://localhost:3306/incident_triage_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "triage_user";
    private static final String DEFAULT_PASSWORD = "TriageApp@123";

    private static String url = DEFAULT_URL;
    private static String user = DEFAULT_USER;
    private static String password = DEFAULT_PASSWORD;

    static {
        loadProperties();
    }

    private static void loadProperties() {
        java.util.Properties props = new java.util.Properties();
        try (java.io.InputStream in = DBConnection.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
                url = props.getProperty("db.url", DEFAULT_URL);
                user = props.getProperty("db.user", DEFAULT_USER);
                password = props.getProperty("db.password", DEFAULT_PASSWORD);
            }
        } catch (Exception e) {
            // Fall back to defaults silently; this is a fresher CLI tool, not production code.
            System.err.println("Warning: could not load db.properties, using defaults. (" + e.getMessage() + ")");
        }
    }

    /**
     * Opens a new JDBC connection. Caller is responsible for closing it
     * (use try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
