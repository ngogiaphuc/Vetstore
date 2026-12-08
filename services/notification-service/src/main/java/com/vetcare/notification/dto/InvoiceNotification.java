package com.vetcare.notification.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoiceNotification(
        String recipientEmail,
        String customerName,
        String appointmentCode,
        BigDecimal amount,
        String paymentMethod,
        String bankCode,
        String transactionNo,
        LocalDateTime paymentTime,
        String status
) {}
