package com.vetcare.notification.controller;

import com.vetcare.notification.dto.*;
import com.vetcare.notification.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final EmailNotificationService emailNotificationService;

    @PostMapping("/booking-confirmation")
    public ResponseEntity<NotificationResponse> booking(
            @RequestBody BookingConfirmationNotification payload) {
        return ResponseEntity.ok(emailNotificationService.sendBookingConfirmation(payload));
    }

    @PostMapping("/invoice")
    public ResponseEntity<NotificationResponse> invoice(
            @RequestBody InvoiceNotification payload) {
        return ResponseEntity.ok(emailNotificationService.sendInvoice(payload));
    }

}
