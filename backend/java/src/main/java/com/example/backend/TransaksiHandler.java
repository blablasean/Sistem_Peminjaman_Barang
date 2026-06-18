package com.example.backend;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class TransaksiHandler extends BaseHandler implements HttpHandler {
    private final TransaksiService transaksiService;

    public TransaksiHandler(TransaksiService transaksiService) {
        this.transaksiService = transaksiService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            if (isPost(exchange) && exchange.getRequestURI().getPath().equals("/api/peminjaman")) {
                handlePeminjaman(exchange);
            } else if (isGet(exchange) && exchange.getRequestURI().getPath().equals("/api/riwayat")) {
                sendJson(exchange, 200, transaksiService.getRiwayat());
            } else {
                sendMethodNotAllowed(exchange);
            }
        } catch (SQLException e) {
            sendError(exchange, 500, "Kesalahan database pada Transaksi.");
        }
    }

    private void handlePeminjaman(HttpExchange exchange) throws IOException, SQLException {
        try {
            Map<String, String> req = parseJsonBody(exchange);
            transaksiService.prosesPeminjaman(req);
            sendJson(exchange, 201, Map.of("success", true, "message", "Peminjaman berhasil."));
        } catch (IllegalArgumentException e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
}