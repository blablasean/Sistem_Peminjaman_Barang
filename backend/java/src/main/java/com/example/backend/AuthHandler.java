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
            if (path.equals("/api/login")) handleLogin(exchange);
            else if (path.equals("/api/register")) handleRegister(exchange);
        } catch (SQLException e) {
            sendError(exchange, 500, "Kesalahan database pada Auth.");
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException, SQLException {
        if (!isPost(exchange)) { sendMethodNotAllowed(exchange); return; }
        Map<String, String> req = parseJsonBody(exchange);
        Map<String, Object> user = userDAO.getUserByEmail(req.get("email"));
        
        // Di sini kita membandingkan plain text, di masa depan gunakan passwordEncoder.matches()
        if (user == null || !user.get("password").equals(req.get("password"))) {
            sendError(exchange, 401, "Email atau password salah.");
            return;
        }
        sendJson(exchange, 200, Map.of("success", true, "userId", user.get("id"), "name", user.get("name"), "role", user.get("role")));
    }

    private void handleRegister(HttpExchange exchange) throws IOException, SQLException {
        if (!isPost(exchange)) { sendMethodNotAllowed(exchange); return; }
        Map<String, String> req = parseJsonBody(exchange);
        String email = req.get("email");
        
        if (userDAO.getUserByEmail(email) != null) {
            sendError(exchange, 409, "Email sudah terdaftar.");
            return;
        }
        
        userDAO.insertUser(null, req.get("name"), email, "Mahasiswa", req.get("password"));
        sendJson(exchange, 201, Map.of("success", true, "message", "Registrasi berhasil."));
    }
}