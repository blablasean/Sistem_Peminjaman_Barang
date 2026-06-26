package com.example.backend;

import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;

public class App {
    private static final int PORT = 8080;
    private static final Path WEB_ROOT = locateWebRoot();

    public static void main(String[] args) throws Exception {
        DatabaseHelper db = new DatabaseHelper();
        UserDAO userDAO = new UserDAO(db);
        IBarangDAO barangDAO = new BarangDAO(db);
        TransaksiDAO transaksiDAO = new TransaksiDAO(db);

        BarangService barangService = new BarangService(barangDAO, transaksiDAO);
        TransaksiService transaksiService = new TransaksiService(transaksiDAO, barangDAO);

        db.initSchema();
        seedData(db); // Menggunakan seedData internal agar konsisten dengan file ini

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        server.createContext("/api/login", exchange -> handleLogin(exchange, db));
        server.createContext("/api/register", exchange -> handleRegister(exchange, db));
        server.createContext("/api/barang", exchange -> handleBarang(exchange, db));
        server.createContext("/api/peminjaman", exchange -> handlePeminjaman(exchange, db));
        server.createContext("/api/riwayat", exchange -> handleRiwayat(exchange, db));
        server.createContext("/", App::handleStatic);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.printf("Server backend berjalan di http://localhost:%d/ (root web: %s)%n", PORT, WEB_ROOT);
    }

    private static void seedData(DatabaseHelper db) throws SQLException {
        if (db.getUserByEmail("admin@toko.com") == null) {
            System.out.println("Melakukan seeding data awal...");
            db.insertUser("u1", "Mahasiswa Instansi", "user@instansi.com", "Mahasiswa", "12345678");
            db.insertUser("u2", "Admin Toko", "admin@toko.com", "Admin", "admin123");
            
            Kamera kamera = new Kamera("b1", "Kamera Sony A7III", "Sony", 350000, "Tersedia", 24.2, "4K");
            kamera.setImageUrl("https://via.placeholder.com/400x300?text=Kamera");
            
            Motor motor = new Motor("b2", "Yamaha NMAX 155", "Yamaha", 150000, "Tersedia", 155, "Matic");
            motor.setImageUrl("https://via.placeholder.com/400x300?text=Motor");

            db.insertBarang(kamera.getId(), kamera.getNama(), kamera.getMerk(), kamera.getStatusPeminjaman(), kamera.getCategory(), kamera.getHarga(), kamera.getImageUrl(), kamera.getImageData(), 0, null, kamera.getMegapixel(), kamera.getResolusi());
            db.insertBarang(motor.getId(), motor.getNama(), motor.getMerk(), motor.getStatusPeminjaman(), motor.getCategory(), motor.getHarga(), motor.getImageUrl(), motor.getImageData(), motor.getCc(), motor.getTipe(), 0.0, null);
        }
    }

    private static Path locateWebRoot() {
        Path current = Paths.get("").toAbsolutePath().normalize();
        for (int i = 0; i < 5; i++) {
            Path candidate = current.resolve("web").normalize();
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
            if (current == null) {
                break;
            }
        }
        return Paths.get("web").toAbsolutePath().normalize();
    }
}
