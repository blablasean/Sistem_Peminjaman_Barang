package com.example.backend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;

public class StaticHandler extends BaseHandler implements HttpHandler {
    private final Path webRoot;

    public StaticHandler(Path webRoot) {
        this.webRoot = webRoot;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String requestPath = exchange.getRequestURI().getPath();
        if (requestPath.equals("/")) {
            sendRedirect(exchange, "/login.html");
            return;
        }

        Path resolved = webRoot.resolve(requestPath.substring(1)).normalize();
        if (!resolved.startsWith(webRoot) || !Files.exists(resolved) || Files.isDirectory(resolved)) {
            sendNotFound(exchange);
            return;
        }

        String contentType = URLConnection.guessContentTypeFromName(resolved.toString());
        byte[] body = Files.readAllBytes(resolved);
        exchange.getResponseHeaders().set("Content-Type", contentType != null ? contentType : "application/octet-stream");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }
}