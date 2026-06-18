package com.example.backend;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class BarangHandler extends BaseHandler implements HttpHandler {
    private final BarangService barangService;

    public BarangHandler(BarangService barangService) {
        this.barangService = barangService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String id = null;
        if (path.startsWith("/api/barang/") && path.length() > "/api/barang/".length()) {
            id = path.substring("/api/barang/".length());
        }

        try {
            if (isGet(exchange) && id == null) {
                sendJson(exchange, 200, barangService.getAll());
            } else if (isPost(exchange) && id == null) {
                handleCreate(exchange);
            } else if (isPut(exchange) && id != null) {
                handleUpdate(exchange, id);
            } else if (isDelete(exchange) && id != null) {
                handleDelete(exchange, id);
            } else {
                sendMethodNotAllowed(exchange);
            }
        } catch (SQLException e) {
            sendError(exchange, 500, "Kesalahan database pada BarangHandler.");
        }
    }

    private void handleCreate(HttpExchange exchange) throws IOException, SQLException {
        Map<String, String> req = parseJsonBody(exchange);
        // Handler sekarang tidak perlu tahu tentang BarangFactory atau UUID
        String id = barangService.createBarang(req);
        sendJson(exchange, 201, Map.of("success", true, "id", id));
    }

    private void handleUpdate(HttpExchange exchange, String id) throws IOException, SQLException {
        Map<String, Object> existing = barangService.getById(id);
        if (existing == null) {
            sendError(exchange, 404, "Barang tidak ditemukan.");
            return;
        }
        Map<String, String> req = parseJsonBody(exchange);
        barangService.updateBarang(id, req);
        sendJson(exchange, 200, Map.of("success", true, "message", "Barang diperbarui."));
    }

    private void handleDelete(HttpExchange exchange, String id) throws IOException, SQLException {
        barangService.deleteBarang(id);
        sendJson(exchange, 200, Map.of("success", true, "message", "Barang dihapus."));
    }
}