package org.example.service.impl;

import org.example.service.NotificationService;

import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;

public class TelegramNotificationService implements NotificationService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final String botToken;

    public TelegramNotificationService() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("telegram.properties")) {
            Properties props = new Properties();
            props.load(is);
            this.botToken = props.getProperty("telegram.botToken");
        } catch (Exception e) {
            throw new RuntimeException("Failed to load telegram.properties", e);
        }
    }

    @Override
    public void sendCode(String destination, String code) {
        try {
            String text = URLEncoder.encode("Your OTP code: " + code, StandardCharsets.UTF_8);
            String url = "https://api.telegram.org/bot" + botToken +
                    "/sendMessage?chat_id=" + destination + "&text=" + text;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            client.send(request, HttpResponse.BodyHandlers.discarding());
        } catch (Exception e) {
            throw new RuntimeException("Failed to send Telegram message", e);
        }
    }
}
