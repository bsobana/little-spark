package com.earringboutique.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class EmailVerificationService {
    private static final Logger logger = LoggerFactory.getLogger(EmailVerificationService.class);

    private final JavaMailSender mailSender;
    private final String frontendUrl;
    private final String mailHost;

    public EmailVerificationService(
            ObjectProvider<JavaMailSender> mailSender,
            @Value("${app.frontend-url:http://localhost:4200}") String frontendUrl,
            @Value("${spring.mail.host:}") String mailHost) {
        this.mailSender = mailSender.getIfAvailable();
        this.frontendUrl = frontendUrl;
        this.mailHost = mailHost;
    }

    public void sendVerificationEmail(String email, String token) {
        String link = frontendUrl + "/verify-email?token=" + token;
        send(email, "Verify your Little Spark account",
                "Welcome to Little Spark. Verify your email using this link:\n" + link);
    }

    public void sendPasswordResetEmail(String email, String token) {
        String link = frontendUrl + "/reset-password?token=" + token;
        send(email, "Reset your Little Spark password",
                "Reset your password using this link:\n" + link);
    }

    private void send(String email, String subject, String text) {
        if (mailHost == null || mailHost.isBlank() || mailSender == null) {
            logger.warn("SMTP is not configured. Email not sent for {}. Use the generated verification/reset flow with test configuration.", email);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
        } catch (Exception exception) {
            logger.error("Could not send email to {}: {}", email, exception.getMessage());
        }
    }
}
