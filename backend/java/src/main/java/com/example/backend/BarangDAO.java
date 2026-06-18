package com.example.backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BarangDAO implements IBarangDAO {
    private final DatabaseHelper db;

    public BarangDAO(DatabaseHelper db) {
        this.db = db;
    }

    /**
     * Menyimpan atau memperbarui objek Barang ke database.
     * Sekarang benar-benar decoupled dari subclass konkret (Motor/Kamera).
     */
    @Override
    public void save(Barang b) throws SQLException {
        Map<String, Object> props = b.toMap();
        
        Object ccObj = props.get("cc");
        int cc = (ccObj instanceof Integer) ? (Integer) ccObj : 0;
        
        Object tipeObj = props.get("tipe");
        String tipe = (tipeObj instanceof String) ? (String) tipeObj : null;
        
        Object mpObj = props.get("megapixel");
        double mp = (mpObj instanceof Double) ? (Double) mpObj : 0.0;
        
        Object resObj = props.get("resolusi");
        String res = (resObj instanceof String) ? (String) resObj : null;

        insertBarang(b.getId(), b.getNama(), b.getMerk(), b.getStatusPeminjaman(), 
            b.getCategory(), b.getHarga(), b.getImageUrl(), b.getImageData(), 
            cc, tipe, mp, res);
    }

    public void insertBarang(String id, String name, String merk, String status, String category, double price, String imageUrl, String imageData, int cc, String tipe, double megapixel, String resolusi) throws SQLException {
        String sql = "MERGE INTO barang (id, name, merk, status, category, price, image_url, image_data, cc, tipe, megapixel, resolusi) KEY(id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = db.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.setString(2, name);
            statement.setString(3, merk);
            statement.setString(4, status);
            statement.setString(5, category);
            statement.setDouble(6, price);
            statement.setString(7, imageUrl);
            statement.setString(8, imageData);
            statement.setInt(9, cc);
            statement.setString(10, tipe);
            statement.setDouble(11, megapixel);
            statement.setString(12, resolusi);
            statement.executeUpdate();
        }
    }

    @Override
    public List<Map<String, Object>> getAllBarang() throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT * FROM barang";
        try (Connection connection = db.getConnection(); Statement statement = connection.createStatement(); ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                Barang b = mapRowToBarang(resultSet);
                if (b != null) list.add(b.toMap());
            }
        }
        return list;
    }

    @Override
    public Map<String, Object> getBarangById(String id) throws SQLException {
        String sql = "SELECT * FROM barang WHERE id = ?";
        try (Connection connection = db.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Barang b = mapRowToBarang(resultSet);
                    return (b != null) ? b.toMap() : null;
                }
            }
        }
        return null;
    }

    @Override
    public void updateBarangStatus(String id, String status) throws SQLException {
        String sql = "UPDATE barang SET status = ? WHERE id = ?";
        try (Connection connection = db.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setString(2, id);
            statement.executeUpdate();
        }
    }

    @Override
    public void deleteBarang(String id) throws SQLException {
        String sql = "DELETE FROM barang WHERE id = ?";
        try (Connection connection = db.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.executeUpdate();
        }
    }

    private Barang mapRowToBarang(ResultSet rs) throws SQLException {
        Map<String, Object> data = new HashMap<>();
        data.put("category", rs.getString("category"));
        data.put("name", rs.getString("name"));
        data.put("merk", rs.getString("merk"));
        data.put("status", rs.getString("status"));
        data.put("price", rs.getDouble("price"));
        data.put("cc", rs.getInt("cc"));
        data.put("tipe", rs.getString("tipe"));
        data.put("megapixel", rs.getDouble("megapixel"));
        data.put("resolusi", rs.getString("resolusi"));

        Barang barang = BarangFactory.createBarang(rs.getString("id"), data);
        if (barang != null) {
            barang.setImageUrl(rs.getString("image_url"));
            barang.setImageData(rs.getString("image_data"));
        }
        return barang;
    }
}