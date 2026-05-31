package org.example.service.impl;

import org.example.service.NotificationService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

public class FileNotificationService implements NotificationService {

    @Override
    public void sendCode(String destination, String code) {
        Path path = Path.of(destination);
        String content = Instant.now() + " OTP: " + code + System.lineSeparator();
        try {
            Files.writeString(path, content,
                    Files.exists(path)
                            ? java.nio.file.StandardOpenOption.APPEND
                            : java.nio.file.StandardOpenOption.CREATE);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write OTP to file", e);
        }
    }
}
