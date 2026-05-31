package org.example.http.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.http.HttpUtil;
import org.example.service.AuthService;

import java.io.IOException;
import java.util.Map;

public class AuthLoginHandler implements HttpHandler {

    private final AuthService authService;

    public AuthLoginHandler(AuthService authService) {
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

            String token = authService.login(username, password);

            HttpUtil.writeJson(exchange, 200, Map.of("token", token));
        } catch (Exception e) {
            HttpUtil.writeJson(exchange, 400, Map.of("error", e.getMessage()));
        }
    }
}
