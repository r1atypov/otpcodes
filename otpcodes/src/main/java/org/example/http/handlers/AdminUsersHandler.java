package org.example.http.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.http.HttpUtil;
import org.example.model.User;
import org.example.service.AdminService;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;

public class AdminUsersHandler implements HttpHandler {

    private final AdminService adminService;

    public AdminUsersHandler(AdminService adminService) {
        this.adminService = adminService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        try {
            if ("GET".equalsIgnoreCase(method)) {
                List<User> users = adminService.listUsers();
                HttpUtil.writeJson(exchange, 200, users);
            } else if ("DELETE".equalsIgnoreCase(method)) {
                URI uri = exchange.getRequestURI();
                String query = uri.getQuery();
                long id = parseId(query);

                adminService.deleteUser(id);

                HttpUtil.writeJson(exchange, 200, Map.of("status", "deleted"));
            } else {
                HttpUtil.methodNotAllowed(exchange);
            }
        } catch (Exception e) {
            HttpUtil.writeJson(exchange, 400, Map.of("error", e.getMessage()));
        }
    }

    private long parseId(String query) {
        if (query == null) throw new IllegalArgumentException("Missing id");
        for (String p : query.split("&")) {
            String[] kv = p.split("=");
            if (kv.length == 2 && kv[0].equals("id")) {
                return Long.parseLong(kv[1]);
            }
        }
        throw new IllegalArgumentException("Missing id");
    }
}
