package com.example.backend;

import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.nio.file.Paths;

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
        
        // Menggunakan handler yang sudah ada
        server.createContext("/api/", new ApiRouter(userDAO, barangService, transaksiService));
        server.createContext("/", new StaticHandler(WEB_ROOT));
        
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();

        System.out.printf("Server backend berjalan di http://localhost:%d/ (root web: %s)%n", PORT, WEB_ROOT);
    }

    private static Path locateWebRoot() {
        Path current = Paths.get("").toAbsolutePath().normalize();
        // Cari folder 'web' hingga 5 level ke atas dari direktori kerja
        for (int i = 0; i < 5 && current != null; i++) {
            Path candidate = current.resolve("web").normalize();
            if (java.nio.file.Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        return Paths.get("web").toAbsolutePath().normalize();
    }
}
