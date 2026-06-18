package com.example.backend;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface IBarangDAO {
    void save(Barang b) throws SQLException;
    List<Map<String, Object>> getAllBarang() throws SQLException;
    Map<String, Object> getBarangById(String id) throws SQLException;
    void updateBarangStatus(String id, String status) throws SQLException;
    void deleteBarang(String id) throws SQLException;
}