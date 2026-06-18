package com.example.backend;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransaksiDAO {
    private final DatabaseHelper db;

    public TransaksiDAO(DatabaseHelper db) {
        this.db = db;
    }

    public void insertTransaksi(String id, String userId, String barangId, String borrowDate, String returnDate, String status, int quantity, String note, double totalCost) throws SQLException {
        String sql = "MERGE INTO transaksi (id, user_id, barang_id, borrow_date, return_date, status, quantity, note, total_cost) KEY(id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = db.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.setString(2, userId);
            statement.setString(3, barangId);
            statement.setDate(4, Date.valueOf(borrowDate));
            statement.setDate(5, Date.valueOf(returnDate));
            statement.setString(6, status);
            statement.setInt(7, quantity);
            statement.setString(8, note);
            statement.setDouble(9, totalCost);
            statement.executeUpdate();
        }
    }

    public List<Map<String, Object>> getAllTransaksi() throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT t.*, u.name AS user_name, b.name AS barang_name, b.image_url, b.image_data " +
                     "FROM transaksi t " +
                     "JOIN users u ON t.user_id = u.id " +
                     "JOIN barang b ON t.barang_id = b.id ORDER BY t.borrow_date DESC";
        try (Connection connection = db.getConnection(); Statement statement = connection.createStatement(); ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", resultSet.getString("id"));
                row.put("user_id", resultSet.getString("user_id"));
                row.put("user_name", resultSet.getString("user_name"));
                row.put("barang_id", resultSet.getString("barang_id"));
                row.put("barang_name", resultSet.getString("barang_name"));
                row.put("image_url", resultSet.getString("image_url"));
                row.put("image_data", resultSet.getString("image_data"));
                row.put("borrow_date", resultSet.getDate("borrow_date").toString());
                row.put("return_date", resultSet.getDate("return_date").toString());
                row.put("status", resultSet.getString("status"));
                row.put("total_cost", resultSet.getDouble("total_cost"));
                row.put("quantity", resultSet.getInt("quantity"));
                row.put("note", resultSet.getString("note"));
                list.add(row);
            }
        }
        return list;
    }
    public void deleteByBarangId(String barangId) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE barang_id = ?";
        try (Connection connection = db.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, barangId);
            statement.executeUpdate();
        }
    }
}