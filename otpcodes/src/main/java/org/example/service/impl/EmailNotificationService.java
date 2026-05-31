package org.example.service.impl;

import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.example.service.NotificationService;

import jakarta.mail.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class EmailNotificationService implements NotificationService {

    private final Session session;
    private final String from;

    public EmailNotificationService() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("email.properties")) {
            Properties props = new Properties();
            props.load(is);
            this.from = props.getProperty("mail.from");
            this.session = Session.getInstance(props);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load email.properties", e);
        }
    }

    @Override
    public void sendCode(String destination, String code) {
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destination));
            message.setSubject("Your OTP code");
            message.setText("Your OTP code: " + code);
            Transport.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
