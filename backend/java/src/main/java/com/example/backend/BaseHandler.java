package com.example.backend;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;

public abstract class BaseHandler {

    protected void sendJson(HttpExchange exchange, int status, Object data) throws IOException {
        byte[] responseBytes;
        if (data instanceof String && !((String) data).startsWith("{") && !((String) data).startsWith("[")) {
            responseBytes = toJson(Map.of("message", data)).getBytes(StandardCharsets.UTF_8);
        } else {
            responseBytes = toJson(data).getBytes(StandardCharsets.UTF_8);
        }
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, responseBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }

    protected Map<String, String> parseJsonBody(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).trim();
        Map<String, String> map = new HashMap<>();
        if (body.isEmpty() || !body.startsWith("{") || !body.endsWith("}")) return map;
        body = body.substring(1, body.length() - 1).trim();
        String[] pairs = body.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String pair : pairs) {
            String[] kv = pair.split(":(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", 2);
            if (kv.length == 2) {
                map.put(trimJson(kv[0]), trimJson(kv[1]));
            }
        }
        return map;
    }

    private String trimJson(String value) {
        String result = value.trim();
        if (result.startsWith("\"") && result.endsWith("\"") && result.length() >= 2) {
            result = result.substring(1, result.length() - 1);
            result = result.replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    protected String toJson(Object value) {
        if (value == null) return "null";
        if (value instanceof String) {
            return quote((String) value);
        }
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof Map) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, Object> entry : ((Map<String, Object>) value).entrySet()) {
                if (!first) sb.append(',');
                sb.append(quote(entry.getKey())).append(':').append(toJson(entry.getValue()));
                first = false;
            }
            return sb.append('}').toString();
        }
        if (value instanceof List) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Object item : (List<Object>) value) {
                if (!first) sb.append(',');
                sb.append(toJson(item));
                first = false;
            }
            return sb.append(']').toString();
        }
        return quote(value.toString());
    }

    private String quote(String text) {
        return '"' + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + '"';
    }

    protected void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, Map.of("success", false, "message", message));
    }

    protected void sendMethodNotAllowed(HttpExchange exchange) throws IOException {
        sendError(exchange, 405, "Metode tidak diizinkan.");
    }

    protected void sendRedirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
    }

    protected void sendNotFound(HttpExchange exchange) throws IOException {
        sendError(exchange, 404, "Halaman atau sumber daya tidak ditemukan.");
    }

    protected boolean isPost(HttpExchange exchange) { return "POST".equalsIgnoreCase(exchange.getRequestMethod()); }
    protected boolean isGet(HttpExchange exchange) { return "GET".equalsIgnoreCase(exchange.getRequestMethod()); }
    protected boolean isPut(HttpExchange exchange) { return "PUT".equalsIgnoreCase(exchange.getRequestMethod()); }
    protected boolean isDelete(HttpExchange exchange) { return "DELETE".equalsIgnoreCase(exchange.getRequestMethod()); }
}