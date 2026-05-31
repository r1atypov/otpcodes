package org.example.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import org.example.util.JwtUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public class JwtAuthHandler implements HttpHandler {

    private final HttpHandler delegate;
    private final Set<String> allowedRoles;

    public JwtAuthHandler(HttpHandler delegate, Set<String> allowedRoles) {
        this.delegate = delegate;
        this.allowedRoles = allowedRoles;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String auth = exchange.getRequestHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            unauthorized(exchange, "Missing or invalid Authorization header");
            return;
        }
        String token = auth.substring("Bearer ".length()).trim();
        try {
            Jws<Claims> jws = JwtUtil.parse(token);
            String role = jws.getBody().get("role", String.class);
            String username = jws.getBody().getSubject();
            if (!allowedRoles.contains(role)) {
                forbidden(exchange, "Forbidden");
                return;
            }
            exchange.setAttribute("username", username);
            exchange.setAttribute("role", role);
            delegate.handle(exchange);
        } catch (Exception e) {
            unauthorized(exchange, "Invalid token");
        }
    }

    private void unauthorized(HttpExchange ex, String msg) throws IOException {
        byte[] body = ("{\"error\":\"" + msg + "\"}").getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(401, body.length);
        ex.getResponseBody().write(body);
        ex.close();
    }

    private void forbidden(HttpExchange ex, String msg) throws IOException {
        byte[] body = ("{\"error\":\"" + msg + "\"}").getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(403, body.length);
        ex.getResponseBody().write(body);
        ex.close();
    }
}
