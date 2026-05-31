package org.example.http.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.http.HttpUtil;
import org.example.service.OtpService;

import java.io.IOException;
import java.util.Map;

public class UserValidateOtpHandler implements HttpHandler {

    private final OtpService otpService;

    public UserValidateOtpHandler(OtpService otpService) {
        this.otpService = otpService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            HttpUtil.methodNotAllowed(exchange);
            return;
        }
        try {
            Map<String, String> body = HttpUtil.readJson(exchange, Map.class);
            String operationId = body.get("operationId");
            String code = body.get("code");

            String username = (String) exchange.getAttribute("username");
            long userId = username.hashCode(); // упрощённо

            boolean ok = otpService.validate(operationId, code, userId);

            HttpUtil.writeJson(exchange, 200, Map.of("valid", ok));
        } catch (Exception e) {
            HttpUtil.writeJson(exchange, 400, Map.of("error", e.getMessage()));
        }
    }
}
