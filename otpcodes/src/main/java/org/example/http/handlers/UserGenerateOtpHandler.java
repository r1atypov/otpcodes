package org.example.http.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.http.HttpUtil;
import org.example.model.OtpCode;
import org.example.service.NotificationService;
import org.example.service.OtpService;

import java.io.IOException;
import java.util.Map;

public class UserGenerateOtpHandler implements HttpHandler {

    private final OtpService otpService;
    private final NotificationService emailService;
    private final NotificationService smsService;
    private final NotificationService telegramService;
    private final NotificationService fileService;

    public UserGenerateOtpHandler(OtpService otpService,
                                  NotificationService emailService,
                                  NotificationService smsService,
                                  NotificationService telegramService,
                                  NotificationService fileService) {
        this.otpService = otpService;
        this.emailService = emailService;
        this.smsService = smsService;
        this.telegramService = telegramService;
        this.fileService = fileService;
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
            String channel = body.get("channel");
            String destination = body.get("destination");

            String username = (String) exchange.getAttribute("username");
            long userId = username.hashCode(); // упрощённо

            OtpCode otp = otpService.generate(operationId, userId);

            NotificationService ns = switch (channel.toUpperCase()) {
                case "EMAIL" -> emailService;
                case "SMS" -> smsService;
                case "TELEGRAM" -> telegramService;
                case "FILE" -> fileService;
                default -> throw new IllegalArgumentException("Unknown channel: " + channel);
            };

            ns.sendCode(destination, otp.getCode());

            HttpUtil.writeJson(exchange, 201, Map.of(
                    "operationId", otp.getOperationId(),
                    "expiresAt", otp.getExpiresAt().toString()
            ));
        } catch (Exception e) {
            HttpUtil.writeJson(exchange, 400, Map.of("error", e.getMessage()));
        }
    }
}