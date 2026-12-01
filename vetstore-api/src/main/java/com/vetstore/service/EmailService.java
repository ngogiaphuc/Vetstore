package com.vetstore.service;

import com.vetstore.entity.Appointment;
import com.vetstore.entity.MedicalRecord;
import com.vetstore.entity.Payment;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:vethub.clinic@gmail.com}")
    private String fromEmail;

    private String formatVND(Object amount) {
        if (amount == null) return "0 Ä‘";
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        return nf.format(amount);
    }

    @Async
    public void sendAppointmentConfirmation(Appointment appointment) {
        if (appointment.getCustomer() == null || appointment.getCustomer().getEmail() == null) {
            return;
        }

        String toEmail = appointment.getCustomer().getEmail();
        String customerName = appointment.getCustomer().getProfile() != null 
                ? appointment.getCustomer().getProfile().getFullName() 
                : appointment.getCustomer().getUsername();

        String petName = appointment.getPet() != null ? appointment.getPet().getName() : "ThÃº cÆ°ng";
        String serviceName = appointment.getService() != null ? appointment.getService().getName() : "KhÃ¡m thÃº y";
        String doctorName = appointment.getDoctor() != null ? appointment.getDoctor().getFullName() : "BÃ¡c sÄ© chá»‰ Ä‘á»‹nh";

        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <head><meta charset="utf-8"/></head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333; margin:0; padding:20px; background:#f4f7f6;">
                <div style="max-width: 600px; margin: 0 auto; background: #fff; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.08);">
                    <div style="background: linear-gradient(135deg, #10B981, #059669); color: white; padding: 25px; text-align: center;">
                        <h1 style="margin: 0; font-size: 24px;">ðŸ¾ VetCare Clinic</h1>
                        <p style="margin: 5px 0 0 0; opacity: 0.9;">XÃ¡c Nháº­n Lá»‹ch Háº¹n KhÃ¡m ThÃº CÆ°ng</p>
                    </div>
                    <div style="padding: 30px;">
                        <p>Xin chÃ o <strong>%s</strong>,</p>
                        <p>Lá»‹ch háº¹n chÄƒm sÃ³c thÃº cÆ°ng cá»§a báº¡n Ä‘Ã£ Ä‘Æ°á»£c tiáº¿p nháº­n thÃ nh cÃ´ng vá»›i thÃ´ng tin chi tiáº¿t dÆ°á»›i Ä‘Ã¢y:</p>
                        
                        <div style="background: #f8fafc; border-left: 4px solid #10B981; padding: 15px; border-radius: 6px; margin: 20px 0;">
                            <p style="margin: 6px 0;"><strong>MÃ£ lá»‹ch háº¹n:</strong> <span style="color:#059669; font-weight:bold;">%s</span></p>
                            <p style="margin: 6px 0;"><strong>BÃ© thÃº cÆ°ng:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>Dá»‹ch vá»¥:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>BÃ¡c sÄ© phá»¥ trÃ¡ch:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>NgÃ y háº¹n:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>Giá» háº¹n:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>Chi phÃ­ dá»± kiáº¿n:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>Tráº¡ng thÃ¡i thanh toÃ¡n:</strong> <span style="color: #eab308; font-weight: bold;">%s</span></p>
                        </div>

                        <p>Vui lÃ²ng Ä‘Æ°a bÃ© thÃº cÆ°ng Ä‘áº¿n trÆ°á»›c giá» háº¹n 10 phÃºt Ä‘á»ƒ bÃ¡c sÄ© chuáº©n bá»‹ chu Ä‘Ã¡o nháº¥t.</p>
                        <p style="margin-top: 30px; font-size: 13px; color: #64748b;">Náº¿u cáº§n há»— trá»£ hoáº·c Ä‘á»•i lá»‹ch, xin liÃªn há»‡ hotline: <strong>1900 888 999</strong>.</p>
                    </div>
                    <div style="background: #f1f5f9; padding: 15px; text-align: center; font-size: 12px; color: #94a3b8;">
                        Â© 2026 VetCare Clinic - Há»‡ Thá»‘ng ChÄƒm SÃ³c Sá»©c Khá»e ThÃº CÆ°ng HÃ ng Äáº§u
                    </div>
                </div>
            </body>
            </html>
            """.formatted(
                customerName,
                appointment.getAppointmentCode(),
                petName,
                serviceName,
                doctorName,
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                formatVND(appointment.getTotalAmount()),
                appointment.getPaymentStatus()
        );

        sendHtmlEmail(toEmail, "ðŸ¾ [VetCare] XÃ¡c nháº­n lá»‹ch háº¹n " + appointment.getAppointmentCode(), htmlContent);
    }

    @Async
    public void sendPaymentReceipt(Payment payment) {
        if (payment.getAppointment() == null || payment.getAppointment().getCustomer() == null) {
            return;
        }

        String toEmail = payment.getAppointment().getCustomer().getEmail();
        String customerName = payment.getAppointment().getCustomer().getProfile() != null 
                ? payment.getAppointment().getCustomer().getProfile().getFullName() 
                : payment.getAppointment().getCustomer().getUsername();

        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <head><meta charset="utf-8"/></head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333; margin:0; padding:20px; background:#f4f7f6;">
                <div style="max-width: 600px; margin: 0 auto; background: #fff; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.08);">
                    <div style="background: linear-gradient(135deg, #3B82F6, #1D4ED8); color: white; padding: 25px; text-align: center;">
                        <h1 style="margin: 0; font-size: 24px;">ðŸ’³ HÃ³a ÄÆ¡n Thanh ToÃ¡n VNPay</h1>
                        <p style="margin: 5px 0 0 0; opacity: 0.9;">VetCare Clinic</p>
                    </div>
                    <div style="padding: 30px;">
                        <p>Xin chÃ o <strong>%s</strong>,</p>
                        <p>Báº¡n Ä‘Ã£ thanh toÃ¡n trá»±c tuyáº¿n thÃ nh cÃ´ng cho lá»‹ch háº¹n táº¡i VetCare Clinic.</p>
                        
                        <div style="background: #f8fafc; border-left: 4px solid #3B82F6; padding: 15px; border-radius: 6px; margin: 20px 0;">
                            <p style="margin: 6px 0;"><strong>MÃ£ lá»‹ch háº¹n:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>Sá»‘ tiá»n:</strong> <span style="color:#1D4ED8; font-size:18px; font-weight:bold;">%s</span></p>
                            <p style="margin: 6px 0;"><strong>Cá»•ng thanh toÃ¡n:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>NgÃ¢n hÃ ng:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>MÃ£ GD VNPay:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>Thá»i gian:</strong> %s</p>
                            <p style="margin: 6px 0;"><strong>Tráº¡ng thÃ¡i:</strong> <span style="color: #10B981; font-weight:bold;">THÃ€NH CÃ”NG</span></p>
                        </div>

                        <p>Cáº£m Æ¡n báº¡n Ä‘Ã£ tin tÆ°á»Ÿng dá»‹ch vá»¥ thÃº y cá»§a chÃºng tÃ´i!</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(
                customerName,
                payment.getAppointment().getAppointmentCode(),
                formatVND(payment.getAmount()),
                payment.getPaymentMethod(),
                payment.getBankCode() != null ? payment.getBankCode() : "VNPay QR",
                payment.getTransactionNo(),
                payment.getPaymentTime()
        );

        sendHtmlEmail(toEmail, "ðŸ’³ [VetCare] HÃ³a Ä‘Æ¡n thanh toÃ¡n VNPay #" + payment.getTransactionNo(), htmlContent);
    }

    private void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail, "VetCare Clinic");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("ÄÃ£ gá»­i email thÃ nh cÃ´ng tá»›i: {}", to);
        } catch (Exception ex) {
            log.warn("KhÃ´ng thá»ƒ gá»­i email tá»›i {}: {}", to, ex.getMessage());
        }
    }
}


