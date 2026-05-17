package com.hms.util;

import java.sql.Connection;
import java.sql.SQLException;

/** Compatibility wrapper for the main database connection class. */
public final class DBConnection {
    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return com.hms.config.DBConnection.getConnection();
    }
}
