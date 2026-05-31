package org.example.http;

import com.sun.net.httpserver.HttpServer;
import org.example.http.handlers.*;
import org.example.service.AdminService;
import org.example.service.AuthService;
import org.example.service.NotificationService;
import org.example.service.OtpService;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Set;

public class HttpServerFactory {

    public static HttpServer create(int port,
                                    AuthService authService,
                                    AdminService adminService,
                                    OtpService otpService,
                                    NotificationService emailService,
                                    NotificationService smsService,
                                    NotificationService telegramService,
                                    NotificationService fileService) throws IOException {

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Auth
        server.createContext("/api/auth/register", new AuthRegisterHandler(authService));
        server.createContext("/api/auth/login", new AuthLoginHandler(authService));

        // Admin
        server.createContext("/api/admin/config",
                new JwtAuthHandler(new AdminConfigHandler(adminService), Set.of("ADMIN")));
        server.createContext("/api/admin/users",
                new JwtAuthHandler(new AdminUsersHandler(adminService), Set.of("ADMIN")));

        // User
        server.createContext("/api/user/otp/generate",
                new JwtAuthHandler(
                        new UserGenerateOtpHandler(otpService, emailService, smsService, telegramService, fileService),
                        Set.of("USER", "ADMIN")));
        server.createContext("/api/user/otp/validate",
                new JwtAuthHandler(new UserValidateOtpHandler(otpService), Set.of("USER", "ADMIN")));

        return server;
    }
}