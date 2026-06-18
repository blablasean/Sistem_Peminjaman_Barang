package com.example.backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:h2:./data/peminjaman;AUTO_SERVER=TRUE";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    public Connection getConnection() throws SQLException {
        try { Class.forName("org.h2.Driver"); } catch (ClassNotFoundException ignored) {}
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public void initSchema() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS users (id VARCHAR PRIMARY KEY, name VARCHAR, email VARCHAR, role VARCHAR, password VARCHAR)");
            statement.execute("CREATE TABLE IF NOT EXISTS barang (id VARCHAR PRIMARY KEY, name VARCHAR, merk VARCHAR, status VARCHAR, category VARCHAR, price DOUBLE, image_url VARCHAR, image_data CLOB, cc INT, tipe VARCHAR, megapixel DOUBLE, resolusi VARCHAR)");
            statement.execute("CREATE TABLE IF NOT EXISTS transaksi (id VARCHAR PRIMARY KEY, user_id VARCHAR, barang_id VARCHAR, borrow_date DATE, return_date DATE, status VARCHAR, quantity INT DEFAULT 1, note VARCHAR(1024), total_cost DOUBLE, FOREIGN KEY (user_id) REFERENCES users(id), FOREIGN KEY (barang_id) REFERENCES barang(id))");
            ensureColumn("transaksi", "quantity INT DEFAULT 1");
            ensureColumn("transaksi", "note VARCHAR(1024)");
            ensureColumn("barang", "image_data CLOB");
            ensureColumn("barang", "merk VARCHAR");
            ensureColumn("barang", "cc INT DEFAULT 0");
            ensureColumn("barang", "tipe VARCHAR");
            ensureColumn("barang", "megapixel DOUBLE DEFAULT 0.0");
            ensureColumn("barang", "resolusi VARCHAR");
        }
    }

    private void ensureColumn(String tableName, String columnExpression) throws SQLException {
        String sql = String.format("ALTER TABLE %s ADD COLUMN %s", tableName, columnExpression);
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            // Hanya abaikan jika error karena kolom sudah ada (SQLState 42S21 untuk H2)
            if (!"42S21".equals(e.getSQLState())) {
                System.err.println("Gagal upgrade skema untuk " + tableName + ": " + e.getMessage());
            }
        }
    }
}
