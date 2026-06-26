package com.example.backend;

import java.io.IOException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class ApiRouter extends BaseHandler implements HttpHandler {
    private final AuthHandler authHandler;
    private final BarangHandler barangHandler;
    private final TransaksiHandler transaksiHandler;

    public ApiRouter(UserDAO userDAO, BarangService barangService, TransaksiService transaksiService) {
        this.authHandler = new AuthHandler(userDAO);
        this.barangHandler = new BarangHandler(barangService);
        this.transaksiHandler = new TransaksiHandler(transaksiService);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        if (path.startsWith("/api/login") || path.startsWith("/api/register")) {
            authHandler.handle(exchange);
        } else if (path.startsWith("/api/barang")) {
            barangHandler.handle(exchange);
        } else if (path.startsWith("/api/peminjaman") || path.startsWith("/api/riwayat")) {
            transaksiHandler.handle(exchange);
        } else {
            sendNotFound(exchange);
        }
    }
}