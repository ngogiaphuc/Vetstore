package com.vetcare.notification.service;

import com.vetcare.notification.dto.BookingConfirmationNotification;
import com.vetcare.notification.dto.InvoiceNotification;
import com.vetcare.notification.dto.NotificationResponse;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@Slf4j
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${mail.enabled:true}")
    private boolean mailEnabled;

    @Value("${smtp.from-name:VetCare Clinic}")
    private String fromName;

    @Value("${smtp.from-email:}")
    private String fromEmail;

    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public NotificationResponse sendBookingConfirmation(BookingConfirmationNotification payload) {
        validateRecipient(payload.recipientEmail());
        String subject = "[VetCare] Xác nhận lịch hẹn " + safe(payload.appointmentCode(), "Không rõ mã");
        String html = """
                <!doctype html><html><head><meta charset="utf-8"></head>
                <body style="font-family:Arial,sans-serif;color:#263238">
                <h2>Xác nhận lịch hẹn VetCare</h2>
                <p>Xin chào <strong>%s</strong>, lịch hẹn của bạn đã được tiếp nhận.</p>
                <ul>
                  <li>Mã lịch hẹn: <strong>%s</strong></li>
                  <li>Thú cưng: %s</li><li>Dịch vụ: %s</li><li>Bác sĩ: %s</li>
                  <li>Ngày hẹn: %s</li><li>Giờ hẹn: %s</li>
                  <li>Chi phí dự kiến: %s</li><li>Trạng thái thanh toán: %s</li>
                </ul>
                <p>Vui lòng đến trước giờ hẹn 10 phút.</p>
                </body></html>
                """.formatted(
                safe(payload.customerName(), "Quý khách"),
                safe(payload.appointmentCode(), "Không rõ"),
                safe(payload.petName(), "Thú cưng"),
                safe(payload.serviceName(), "Khám thú y"),
                safe(payload.doctorName(), "Chưa chỉ định"),
                payload.appointmentDate() != null ? payload.appointmentDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "Chưa cập nhật",
                payload.appointmentTime() != null ? payload.appointmentTime().format(DateTimeFormatter.ofPattern("HH:mm")) : "Chưa cập nhật",
                formatVnd(payload.totalAmount()),
                safe(payload.paymentStatus(), "UNPAID"));
        return send(subject, html, payload.recipientEmail());
    }

    public NotificationResponse sendInvoice(InvoiceNotification payload) {
        validateRecipient(payload.recipientEmail());
        String subject = "[VetCare] Hóa đơn thanh toán #" + safe(payload.transactionNo(), payload.appointmentCode());
        String html = """
                <!doctype html><html><head><meta charset="utf-8"></head>
                <body style="font-family:Arial,sans-serif;color:#263238">
                <h2>Hóa đơn thanh toán VetCare</h2>
                <p>Xin chào <strong>%s</strong>, thanh toán của bạn đã được ghi nhận.</p>
                <ul>
                  <li>Mã lịch hẹn: %s</li><li>Số tiền: <strong>%s</strong></li>
                  <li>Phương thức: %s</li><li>Ngân hàng: %s</li>
                  <li>Mã giao dịch VNPay: %s</li><li>Thời gian: %s</li>
                  <li>Trạng thái: <strong>%s</strong></li>
                </ul>
                </body></html>
                """.formatted(
                safe(payload.customerName(), "Quý khách"),
                safe(payload.appointmentCode(), "Không rõ"),
                formatVnd(payload.amount()),
                safe(payload.paymentMethod(), "VNPay"),
                safe(payload.bankCode(), "VNPay QR"),
                safe(payload.transactionNo(), "Không rõ"),
                payload.paymentTime() != null ? payload.paymentTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "Chưa cập nhật",
                safe(payload.status(), "SUCCESS"));
        return send(subject, html, payload.recipientEmail());
    }

    private NotificationResponse send(String subject, String html, String recipient) {
        if (!mailEnabled) {
            log.info("Mail disabled; notification queued without SMTP delivery for {}", recipient);
            return new NotificationResponse("QUEUED", null, recipient);
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail, fromName);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
            String messageId = message.getMessageID();
            log.info("Email sent; recipient={}, messageId={}", recipient, messageId);
            return new NotificationResponse("SENT", messageId, recipient);
        } catch (Exception ex) {
            log.warn("SMTP delivery failed; recipient={}, error={}", recipient, ex.getMessage());
            throw new IllegalStateException("SMTP delivery failed: " + ex.getMessage(), ex);
        }
    }

    private void validateRecipient(String recipient) {
        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException("recipientEmail is required");
        }
    }

    private String formatVnd(java.math.BigDecimal amount) {
        if (amount == null) return "0 đ";
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        return format.format(amount);
    }

    private String safe(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
