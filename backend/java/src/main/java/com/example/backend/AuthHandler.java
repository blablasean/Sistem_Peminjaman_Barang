package com.example.backend;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class AuthHandler extends BaseHandler implements HttpHandler {
    private final UserDAO userDAO;

    public AuthHandler(UserDAO userDAO) { this.userDAO = userDAO; }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try {
            switch (path) {
                case "/api/login" -> handleLogin(exchange);
                case "/api/register" -> handleRegister(exchange);
                default -> sendNotFound(exchange);
            }
        } catch (SQLException e) {
            sendError(exchange, 500, "Kesalahan database pada Auth.");
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException, SQLException {
        if (!isPost(exchange)) { sendMethodNotAllowed(exchange); return; }
        Map<String, String> req = parseJsonBody(exchange);
        String email = req.get("email");
        String password = req.get("password");

        if (email == null || password == null) {
            sendError(exchange, 400, "Email dan password wajib diisi.");
            return;
        }

        Map<String, Object> user = userDAO.getUserByEmail(email);
        
        // Peringatan: Jangan gunakan plain text di produksi.
        // Seharusnya: if (user == null || !BCrypt.checkpw(req.get("password"), (String) user.get("password")))
        if (user == null || !user.get("password").equals(req.get("password"))) {
            sendError(exchange, 401, "Email atau password salah.");
            return;
        }

        // Menggunakan HashMap biasa karena Map.of tidak mendukung nilai null dari database
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("success", true);
        response.put("userId", user.get("id"));
        response.put("name", user.get("name"));
        response.put("role", user.get("role"));
        sendJson(exchange, 200, response);
    }

    private void handleRegister(HttpExchange exchange) throws IOException, SQLException {
        if (!isPost(exchange)) { sendMethodNotAllowed(exchange); return; }
        Map<String, String> req = parseJsonBody(exchange);
        String email = req.get("email");
        String name = req.get("name");
        String password = req.get("password");

        if (email == null || name == null || password == null) {
            sendError(exchange, 400, "Data registrasi tidak lengkap.");
            return;
        }
        
        if (userDAO.getUserByEmail(email) != null) {
            sendError(exchange, 409, "Email sudah terdaftar.");
            return;
        }
        
        userDAO.insertUser(null, name, email, "Mahasiswa", password);
        sendJson(exchange, 201, Map.of("success", true, "message", "Registrasi berhasil."));
    }
}