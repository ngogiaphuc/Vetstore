package com.vetcare.notification;

import com.vetcare.notification.dto.BookingConfirmationNotification;
import com.vetcare.notification.dto.InvoiceNotification;
import com.vetcare.notification.dto.NotificationResponse;
import com.vetcare.notification.service.EmailNotificationService;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmailNotificationServiceTest {

    private JavaMailSender mailSender;
    private EmailNotificationService service;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        service = new EmailNotificationService(mailSender);
        ReflectionTestUtils.setField(service, "mailEnabled", true);
        ReflectionTestUtils.setField(service, "fromName", "VetCare Clinic");
        ReflectionTestUtils.setField(service, "fromEmail", "clinic@example.com");
    }

    @Test
    void sendsBookingConfirmationWithMockSmtp() throws Exception {
        MimeMessage message = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(message);

        NotificationResponse response = service.sendBookingConfirmation(
                new BookingConfirmationNotification(
                        "customer@example.com", "Nguyen Van A", "VET-001", "Milo",
                        "Kham tong quat", "Dr. Linh", LocalDate.of(2026, 12, 2),
                        LocalTime.of(9, 30), new BigDecimal("250000"), "UNPAID"));

        assertEquals("SENT", response.status());
        verify(mailSender).send(message);
    }

    @Test
    void sendsInvoiceWithMockSmtp() throws Exception {
        MimeMessage message = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(message);

        NotificationResponse response = service.sendInvoice(
                new InvoiceNotification(
                        "customer@example.com", "Nguyen Van A", "VET-001",
                        new BigDecimal("250000"), "VNPAY", "NCB",
                        "123456", LocalDateTime.of(2026, 12, 2, 10, 0), "SUCCESS"));

        assertEquals("SENT", response.status());
        verify(mailSender).send(message);
    }

    @Test
    void rejectsMissingRecipient() {
        assertThrows(IllegalArgumentException.class,
                () -> service.sendBookingConfirmation(
                        new BookingConfirmationNotification(
                                "", "Customer", "VET-001", "Milo", "Kham",
                                "Dr. Linh", LocalDate.now(), LocalTime.now(),
                                BigDecimal.ZERO, "UNPAID")));
    }
}
