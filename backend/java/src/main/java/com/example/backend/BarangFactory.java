package com.example.backend;

import java.util.Map;

public class BarangFactory {
    /**
     * Menciptakan objek Barang berdasarkan data Map.
     * Menggunakan wildcard <String, ?> agar bisa menerima Map dari Handler (String)
     * maupun Map hasil konversi dari ResultSet (Object).
     */
    public static Barang createBarang(String id, Map<String, ?> req) {
        String category = getString(req, "category", "");
        String name = getString(req, "name", "Unnamed");
        String merk = getString(req, "merk", "Unknown");
        double price = Double.parseDouble(getString(req, "price", "0"));
        String status = getString(req, "status", "Tersedia");

        if ("Motor".equalsIgnoreCase(category)) {
            int cc = Integer.parseInt(getString(req, "cc", "0"));
            return new Motor(id, name, merk, price, status, cc, getString(req, "tipe", "Standard"));
        } else if ("Kamera".equalsIgnoreCase(category)) {
            double mp = Double.parseDouble(getString(req, "megapixel", "0"));
            return new Kamera(id, name, merk, price, status, mp, getString(req, "resolusi", "FullHD"));
        }
        return null;
    }

    private static String getString(Map<String, ?> map, String key, String defaultValue) {
        Object val = map.get(key);
        if (val == null) return defaultValue;
        return val.toString();
    }
}