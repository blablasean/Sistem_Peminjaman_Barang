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
        DataSeeder.seedData(userDAO, barangService);

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        AuthHandler authHandler = new AuthHandler(userDAO);
        BarangHandler barangHandler = new BarangHandler(barangService);
        TransaksiHandler transaksiHandler = new TransaksiHandler(transaksiService);

        server.createContext("/api/login", authHandler);
        server.createContext("/api/register", authHandler);
        server.createContext("/api/barang", barangHandler);
        server.createContext("/api/peminjaman", transaksiHandler);
        server.createContext("/api/riwayat", transaksiHandler);

        server.createContext("/", new StaticHandler(WEB_ROOT));
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.printf("Server backend berjalan di http://localhost:%d/ (root web: %s)%n", PORT, WEB_ROOT);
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
