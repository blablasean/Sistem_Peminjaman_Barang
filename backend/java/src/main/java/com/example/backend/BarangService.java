package com.example.backend;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BarangService {
    private final IBarangDAO barangDAO;
    private final TransaksiDAO transaksiDAO;

    public BarangService(IBarangDAO barangDAO, TransaksiDAO transaksiDAO) {
        this.barangDAO = barangDAO;
        this.transaksiDAO = transaksiDAO;
    }

    public String createBarang(Map<String, String> req) throws SQLException {
        String id = "b" + UUID.randomUUID().toString().replaceAll("[^0-9]", "").substring(0, 8);
        Barang barang = BarangFactory.createBarang(id, req);
        if (barang != null) {
            processAndSave(barang, req);
        }
        return id;
    }

    public void updateBarang(String id, Map<String, String> req) throws SQLException {
        Barang barang = BarangFactory.createBarang(id, req);
        if (barang != null) {
            processAndSave(barang, req);
        }
    }

    private void processAndSave(Barang b, Map<String, String> req) throws SQLException {
        b.setImageUrl(req.get("image_url") != null ? req.get("image_url") : "https://via.placeholder.com/400x300?text=" + b.getCategory());
        b.setImageData(req.get("image_data"));
        barangDAO.save(b);
    }

    // Menambahkan method untuk memudahkan Seeder tanpa perlu Map manual
    public void saveDirectly(Barang b) throws SQLException {
        b.setImageUrl(b.getImageUrl() != null ? b.getImageUrl() : "https://via.placeholder.com/400x300?text=" + b.getCategory());
        barangDAO.save(b);
    }

    public void deleteBarang(String id) throws SQLException {
        transaksiDAO.deleteByBarangId(id);
        barangDAO.deleteBarang(id);
    }

    public List<Map<String, Object>> getAll() throws SQLException { return barangDAO.getAllBarang(); }
    public Map<String, Object> getById(String id) throws SQLException { return barangDAO.getBarangById(id); }
}