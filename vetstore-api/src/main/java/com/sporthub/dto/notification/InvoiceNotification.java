package com.sporthub.dto.notification;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
@Builder
public class InvoiceNotification {
    String recipientEmail;
    String customerName;
    String appointmentCode;
    BigDecimal amount;
    String paymentMethod;
    String bankCode;
    String transactionNo;
    LocalDateTime paymentTime;
    String status;
}
