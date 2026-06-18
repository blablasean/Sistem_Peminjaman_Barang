package com.example.backend;

import java.sql.SQLException;
import java.util.Map;

public class DataSeeder {
    public static void seedData(UserDAO userDAO, BarangService barangService) throws SQLException {
        if (userDAO.getUserByEmail("admin@toko.com") == null) {
            System.out.println("Melakukan seeding data awal ke database...");
            userDAO.insertUser("u1", "Mahasiswa Instansi", "user@instansi.com", "Mahasiswa", "12345678");
            
            Barang kamera = BarangFactory.createBarang("b1", Map.of(
                "category", "Kamera",
                "name", "Kamera Sony A7III",
                "merk", "Sony",
                "price", "350000",
                "status", "Tersedia",
                "megapixel", "24.2",
                "resolusi", "4K"
            ));
            
            Barang motor = BarangFactory.createBarang("b2", Map.of(
                "category", "Motor",
                "name", "Yamaha NMAX 155",
                "merk", "Yamaha",
                "price", "150000",
                "status", "Tersedia",
                "cc", "155",
                "tipe", "Matic"
            ));

            barangService.saveDirectly(kamera);
            barangService.saveDirectly(motor);
        }
    }
}