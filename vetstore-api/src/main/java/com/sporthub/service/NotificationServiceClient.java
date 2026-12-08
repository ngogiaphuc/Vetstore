package com.sporthub.service;

import com.sporthub.dto.notification.BookingConfirmationNotification;
import com.sporthub.dto.notification.InvoiceNotification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import jakarta.annotation.PostConstruct;

@Service
@Slf4j
public class NotificationServiceClient {

    private final RestTemplate restTemplate;

    @Value("${notification.service.url:http://localhost:4001}")
    private String serviceUrl;

    @Value("${notification.service.api-key:change-me-in-production}")
    private String apiKey;

    @Value("${notification.service.timeout-ms:5000}")
    private int timeoutMs;

    public NotificationServiceClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        this.restTemplate = new RestTemplate(factory);
    }

    @PostConstruct
    void configureTimeout() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutMs);
        factory.setReadTimeout(timeoutMs);
        restTemplate.setRequestFactory(factory);
    }

    public void sendBookingConfirmation(BookingConfirmationNotification payload) {
        post("/api/v1/notifications/booking-confirmation", payload);
    }

    public void sendInvoice(InvoiceNotification payload) {
        post("/api/v1/notifications/invoice", payload);
    }

    private void post(String path, Object payload) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Internal-Api-Key", apiKey);

        int attempts = 2;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                restTemplate.postForEntity(
                        serviceUrl + path,
                        new HttpEntity<>(payload, headers),
                        Object.class);
                log.info("Notification delivered to {} on attempt {}", path, attempt);
                return;
            } catch (ResourceAccessException ex) {
                log.warn("Notification service unavailable for {} attempt {}/{}: {}",
                        path, attempt, attempts, ex.getMessage());
            } catch (Exception ex) {
                log.warn("Notification request failed for {} attempt {}/{}: {}",
                        path, attempt, attempts, ex.getMessage());
            }
        }
        log.error("Notification delivery failed after {} attempts: {}", attempts, path);
    }
}
