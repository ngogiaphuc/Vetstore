package com.sporthub.service;

import com.sporthub.dto.notification.BookingConfirmationNotification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.response.MockRestResponseCreators;
import org.springframework.web.client.RestTemplate;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.ExpectedCount.twice;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;

import org.springframework.http.HttpMethod;

class NotificationServiceClientTest {

    private NotificationServiceClient client;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        client = new NotificationServiceClient();
        ReflectionTestUtils.setField(client, "serviceUrl", "http://notification.test");
        ReflectionTestUtils.setField(client, "apiKey", "internal-test-key");
        ReflectionTestUtils.setField(client, "timeoutMs", 100);
        client.configureTimeout();
        RestTemplate restTemplate = (RestTemplate) ReflectionTestUtils.getField(client, "restTemplate");
        server = MockRestServiceServer.bindTo(restTemplate).build();
    }

    @Test
    void sendsBookingPayloadAndAccepts200() {
        server.expect(once(), requestTo("http://notification.test/api/v1/notifications/booking-confirmation"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Internal-Api-Key", "internal-test-key"))
                .andExpect(jsonPath("$.appointmentCode").value("VET-001"))
                .andRespond(MockRestResponseCreators.withSuccess("{\"status\":\"SENT\"}", MediaType.APPLICATION_JSON));

        client.sendBookingConfirmation(BookingConfirmationNotification.builder()
                .recipientEmail("customer@example.com")
                .customerName("Test")
                .appointmentCode("VET-001")
                .petName("Milo")
                .serviceName("Kham")
                .doctorName("Dr. Linh")
                .appointmentDate(LocalDate.now())
                .appointmentTime(LocalTime.of(9, 30))
                .totalAmount(BigDecimal.TEN)
                .paymentStatus("UNPAID")
                .build());

        server.verify();
    }

    @Test
    void doesNotThrowWhenServiceIsDown() {
        server.expect(twice(), requestTo("http://notification.test/api/v1/notifications/booking-confirmation"))
                .andRespond(MockRestResponseCreators.withServerError());

        client.sendBookingConfirmation(BookingConfirmationNotification.builder()
                .recipientEmail("customer@example.com")
                .appointmentCode("VET-002")
                .build());

        server.verify();
    }
}
