package com.github.thoughtstorm06.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabasePool {
    private static HikariDataSource dataSource;

    public static void testConnection() {
    try (Connection conn = getConnection()) {
        if (conn != null && !conn.isClosed()) {
            System.out.println("Successfully connected to MySQL database: " + conn.getMetaData().getURL());
        }
    } catch (SQLException e) {
        System.err.println("Database Connection Failed!");
        e.printStackTrace();
    }
}

    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/message_db");
        config.setUsername("root");
        config.setPassword("Troze_2024");
        
        config.setMaximumPoolSize(20); // Allow 10 simultaneous threads
        config.setIdleTimeout(300000); // Clean up unused connections
        
        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
    // Add this to clean up properly
    public static void shutdown() {
        if (dataSource != null) {
            dataSource.close();
        }
    }

}
