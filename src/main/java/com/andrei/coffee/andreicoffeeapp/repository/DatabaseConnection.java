package com.andrei.coffee.andreicoffeeapp.repository;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (input == null) {
                throw new RuntimeException("error: database.properties file missing");
            }
            properties.load(input);
        } catch (Exception e) {
            throw new RuntimeException("error: failed to load database config", e);
        }
    }

    /**
     * provides a new connection to the database
     *
     * @return a connection object
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password")
        );
    }
}