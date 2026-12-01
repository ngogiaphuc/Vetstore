package com.vetcare.notification.controller;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@Slf4j
public class HealthController {

    private final JavaMailSender mailSender;

    @Value("${mail.enabled:true}")
    private boolean mailEnabled;

    public HealthController(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "UP");
        result.put("mailEnabled", mailEnabled);
        if (mailEnabled) {
            try {
                if (mailSender instanceof org.springframework.mail.javamail.JavaMailSenderImpl impl) {
                    impl.getSession();
                    impl.testConnection();
                    result.put("smtp", "UP");
                } else {
                    result.put("smtp", "UNAVAILABLE");
                }
            } catch (Exception ex) {
                result.put("smtp", "DOWN");
                result.put("smtpError", ex.getMessage());
                log.warn("SMTP health check failed: {}", ex.getMessage());
            }
        } else {
            result.put("smtp", "DISABLED");
        }
        return result;
    }
}
