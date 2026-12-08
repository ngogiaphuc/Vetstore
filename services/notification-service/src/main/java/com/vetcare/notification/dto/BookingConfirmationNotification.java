package com.vetcare.notification.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record BookingConfirmationNotification(
        String recipientEmail,
        String customerName,
        String appointmentCode,
        String petName,
        String serviceName,
        String doctorName,
        LocalDate appointmentDate,
        LocalTime appointmentTime,
        BigDecimal totalAmount,
        String paymentStatus
) {}
