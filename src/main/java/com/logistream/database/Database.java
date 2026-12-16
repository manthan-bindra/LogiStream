package com.logistream.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private Database() {}
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DatabaseConfig.URL, DatabaseConfig.USER, DatabaseConfig.PASSWORD);
    }
    public static boolean isAvailable() {
        try (Connection connection = getConnection()) { return connection.isValid(2); }
        catch (SQLException ex) { return false; }
    }
}
