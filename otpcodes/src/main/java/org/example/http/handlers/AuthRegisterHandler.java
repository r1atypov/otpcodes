package org.example.http.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.http.HttpUtil;
import org.example.model.UserRole;
import org.example.service.AuthService;

import java.io.IOException;
import java.util.Map;

public class AuthRegisterHandler implements HttpHandler {

    private final AuthService authService;

    public AuthRegisterHandler(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            HttpUtil.methodNotAllowed(exchange);
            return;
        }
        try {
            Map<String, String> body = HttpUtil.readJson(exchange, Map.class);
            String username = body.get("username");
            String password = body.get("password");
            String roleStr = body.getOrDefault("role", "USER");

            var user = authService.register(username, password, UserRole.valueOf(roleStr));

            HttpUtil.writeJson(exchange, 201, Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "role", user.getRole().name()
            ));
        } catch (Exception e) {
            HttpUtil.writeJson(exchange, 400, Map.of("error", e.getMessage()));
        }
    }
}
