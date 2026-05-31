package org.example;

import org.example.dao.OtpCodeDao;
import org.example.dao.OtpConfigDao;
import org.example.dao.UserDao;
import org.example.http.HttpServerFactory;
import org.example.service.AdminService;
import org.example.service.AuthService;
import org.example.service.NotificationService;
import org.example.service.OtpService;
import org.example.service.impl.EmailNotificationService;
import org.example.service.impl.FileNotificationService;
import org.example.service.impl.SmsNotificationService;
import org.example.service.impl.TelegramNotificationService;
import org.example.util.Db;
import org.example.util.JwtUtil;
import org.example.util.Scheduler;

import java.io.IOException;
import java.util.Properties;

public class App {
    public static void main(String[] args) throws IOException {
        // Загружаем application.properties
        Properties props = new Properties();
        try (var is = App.class.getClassLoader().getResourceAsStream("application.properties")) {
            props.load(is);
        }

        // Инициализация утилит
        Db.init(props);
        JwtUtil.init(props);

        // DAO
        UserDao userDao = new UserDao();
        OtpConfigDao otpConfigDao = new OtpConfigDao();
        OtpCodeDao otpCodeDao = new OtpCodeDao();

        // Services
        AuthService authService = new AuthService(userDao);
        OtpService otpService = new OtpService(otpCodeDao, otpConfigDao);
        AdminService adminService = new AdminService(userDao, otpConfigDao, otpCodeDao);

        // Notification channels
        NotificationService emailService = new EmailNotificationService();
        NotificationService smsService = new SmsNotificationService();
        NotificationService telegramService = new TelegramNotificationService();
        NotificationService fileService = new FileNotificationService();

        // Start scheduler (expire old OTP codes)
        Scheduler.start(otpService);

        // HTTP server
        int port = Integer.parseInt(props.getProperty("server.port", "8080"));
        var server = HttpServerFactory.create(
                port,
                authService,
                adminService,
                otpService,
                emailService,
                smsService,
                telegramService,
                fileService
        );

        server.start();
        System.out.println("OTP service started on port " + port);
    }
}
