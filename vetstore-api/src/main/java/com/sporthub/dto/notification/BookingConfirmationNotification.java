package com.sporthub.dto.notification;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Value
@Builder
public class BookingConfirmationNotification {
    String recipientEmail;
    String customerName;
    String appointmentCode;
    String petName;
    String serviceName;
    String doctorName;
    LocalDate appointmentDate;
    LocalTime appointmentTime;
    BigDecimal totalAmount;
    String paymentStatus;
}
