package com.example.backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class UserDAO {
    private final DatabaseHelper db;

    public UserDAO(DatabaseHelper db) {
        this.db = db;
    }

    public void insertUser(String id, String name, String email, String role, String password) throws SQLException {
        if (id == null) {
            id = "u" + UUID.randomUUID().toString().replaceAll("[^0-9]", "").substring(0, 8);
        }
        // Secara profesional, di sini seharusnya dilakukan hashing
        // String passwordToSave = hashFunction(password);
        String sql = "MERGE INTO users (id, name, email, role, password) KEY(id) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = db.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.setString(2, name);
            statement.setString(3, email);
            statement.setString(4, role);
            statement.setString(5, password);
            statement.executeUpdate();
        }
    }

    public Map<String, Object> getUserByEmail(String email) throws SQLException {
        String sql = "SELECT id, name, email, role, password FROM users WHERE email = ?";
        try (Connection connection = db.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("id", resultSet.getString("id"));
                    row.put("name", resultSet.getString("name"));
                    row.put("email", resultSet.getString("email"));
                    row.put("role", resultSet.getString("role"));
                    row.put("password", resultSet.getString("password"));
                    return row;
                }
            }
        }
        return null;
    }
}