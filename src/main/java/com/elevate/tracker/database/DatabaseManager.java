package com.elevate.tracker.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:expenses.db";

    static {
        // Load the SQLite JDBC driver explicitly to avoid issues in shaded JARS
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Failed to load SQLite JDBC driver.");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        String createCategoriesTable = "CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT UNIQUE NOT NULL, " +
                "color TEXT NOT NULL" +
                ");";

        String createExpensesTable = "CREATE TABLE IF NOT EXISTS expenses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "category_id INTEGER NOT NULL, " +
                "amount REAL NOT NULL, " +
                "date TEXT NOT NULL, " + // YYYY-MM-DD
                "description TEXT, " +
                "FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE" +
                ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Enable foreign keys in SQLite
            stmt.execute("PRAGMA foreign_keys = ON;");
            
            stmt.execute(createCategoriesTable);
            stmt.execute(createExpensesTable);

            // Populate default categories if empty
            String checkCategories = "SELECT COUNT(*) FROM categories;";
            try (ResultSet rs = stmt.executeQuery(checkCategories)) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute("INSERT INTO categories (name, color) VALUES ('Food & Dining', '#FF6B6B');");
                    stmt.execute("INSERT INTO categories (name, color) VALUES ('Shopping', '#4D96FF');");
                    stmt.execute("INSERT INTO categories (name, color) VALUES ('Transportation', '#6BCB77');");
                    stmt.execute("INSERT INTO categories (name, color) VALUES ('Utilities & Bills', '#FFA900');");
                    stmt.execute("INSERT INTO categories (name, color) VALUES ('Entertainment', '#B100E8');");
                    stmt.execute("INSERT INTO categories (name, color) VALUES ('Health & Fitness', '#10B981');");
                    stmt.execute("INSERT INTO categories (name, color) VALUES ('Other', '#6B7280');");
                }
            }

        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
