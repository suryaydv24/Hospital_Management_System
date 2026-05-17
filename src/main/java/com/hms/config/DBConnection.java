package com.hms.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Creates JDBC connections to the XAMPP MySQL database. */
public class DBConnection {
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = getenv("HMS_DB_URL", "jdbc:mysql://localhost:3306/hospital_db?useSSL=false&serverTimezone=UTC");
    private static final String USERNAME = getenv("HMS_DB_USER", "root");
    private static final String PASSWORD = getenv("HMS_DB_PASSWORD", "");

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found. Add mysql-connector-j JAR to WEB-INF/lib.", e);
        }
    }

    private static String getenv(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
