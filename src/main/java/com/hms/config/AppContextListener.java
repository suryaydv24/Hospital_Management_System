package com.hms.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Enumeration;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class AppContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            ensureBillPaymentColumns();
        } catch (SQLException e) {
            sce.getServletContext().log("Unable to prepare billing payment columns.", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ClassLoader webAppClassLoader = Thread.currentThread().getContextClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();

        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == webAppClassLoader) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException ignored) {
                    // Tomcat is already stopping; avoid blocking shutdown on cleanup logging.
                }
            }
        }

        AbandonedConnectionCleanupThread.checkedShutdown();
    }

    private void ensureBillPaymentColumns() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            addColumnIfMissing(con, "payment_method", "ALTER TABLE bills ADD COLUMN payment_method VARCHAR(40) NULL");
            addColumnIfMissing(con, "payment_reference", "ALTER TABLE bills ADD COLUMN payment_reference VARCHAR(100) NULL");
            addColumnIfMissing(con, "paid_at", "ALTER TABLE bills ADD COLUMN paid_at TIMESTAMP NULL");
        }
    }

    private void addColumnIfMissing(Connection con, String column, String sql) throws SQLException {
        DatabaseMetaData metaData = con.getMetaData();
        try (ResultSet columns = metaData.getColumns(null, null, "bills", column)) {
            if (columns.next()) {
                return;
            }
        }
        try (Statement statement = con.createStatement()) {
            statement.executeUpdate(sql);
        }
    }
}
