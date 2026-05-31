package org.example.http.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.http.HttpUtil;
import org.example.model.OtpConfig;
import org.example.service.AdminService;

import java.io.IOException;
import java.util.Map;

public class AdminConfigHandler implements HttpHandler {

    private final AdminService adminService;

    public AdminConfigHandler(AdminService adminService) {
        this.adminService = adminService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        try {
            if ("GET".equalsIgnoreCase(method)) {
                OtpConfig cfg = adminService.getConfig();
                HttpUtil.writeJson(exchange, 200, Map.of(
                        "codeLength", cfg.getCodeLength(),
                        "ttlSeconds", cfg.getTtlSeconds()
                ));
            } else if ("POST".equalsIgnoreCase(method)) {
                Map<String, Object> body = HttpUtil.readJson(exchange, Map.class);
                int codeLength = (Integer) body.get("codeLength");
                int ttlSeconds = (Integer) body.get("ttlSeconds");

                adminService.updateConfig(codeLength, ttlSeconds);

                HttpUtil.writeJson(exchange, 200, Map.of("status", "ok"));
            } else {
                HttpUtil.methodNotAllowed(exchange);
            }
        } catch (Exception e) {
            HttpUtil.writeJson(exchange, 400, Map.of("error", e.getMessage()));
        }
    }
}
