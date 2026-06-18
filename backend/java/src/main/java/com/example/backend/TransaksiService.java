package com.example.backend;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TransaksiService {
    private final TransaksiDAO transaksiDAO;
    private final IBarangDAO barangDAO;

    public TransaksiService(TransaksiDAO transaksiDAO, IBarangDAO barangDAO) {
        this.transaksiDAO = transaksiDAO;
        this.barangDAO = barangDAO;
    }

    public String prosesPeminjaman(Map<String, String> req) throws SQLException, IllegalArgumentException {
        String bId = req.get("barang_id");
        Map<String, Object> barang = barangDAO.getBarangById(bId);

        if (barang == null) throw new IllegalArgumentException("Barang tidak ditemukan.");
        if (!"Tersedia".equalsIgnoreCase(String.valueOf(barang.get("status")))) {
            throw new IllegalArgumentException("Barang tidak tersedia.");
        }

        String tId = "t" + UUID.randomUUID().toString().replaceAll("[^0-9]", "").substring(0, 8);
        int qty = Integer.parseInt(req.getOrDefault("quantity", "1"));
        double price = Double.parseDouble(String.valueOf(barang.get("price")));
        double totalCost = price * qty;
        
        transaksiDAO.insertTransaksi(tId, req.get("userId"), bId, req.get("borrow_date"), 
            req.get("return_date"), "Dipinjam", qty, req.get("note"), totalCost);
        
        barangDAO.updateBarangStatus(bId, "Dipinjam");
        return tId;
    }

    public List<Map<String, Object>> getRiwayat() throws SQLException {
        return transaksiDAO.getAllTransaksi();
    }
}