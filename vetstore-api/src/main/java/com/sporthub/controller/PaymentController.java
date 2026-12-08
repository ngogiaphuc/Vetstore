package com.sporthub.controller;

import com.sporthub.entity.Payment;
import com.sporthub.repository.PaymentRepository;
import com.sporthub.service.VNPayService;
import com.sporthub.service.VNPayService.VNPayOutcome;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final VNPayService vnPayService;
    private final PaymentRepository paymentRepository;

    @PostMapping("/create-vnpay-url")
    public ResponseEntity<Map<String, String>> createPaymentUrl(
            @RequestBody Map<String, Long> request,
            HttpServletRequest httpServletRequest) {
        Long appointmentId = request.get("appointmentId");
        String paymentUrl = vnPayService.createPaymentUrl(appointmentId, resolveClientIp(httpServletRequest));
        return ResponseEntity.ok(Map.of("paymentUrl", paymentUrl));
    }

    /** Return URL: frontend gọi sau khi VNPay chuyển khách về trang kết quả. */
    @GetMapping("/vnpay-return")
    public ResponseEntity<Map<String, Object>> vnpayReturn(
            @RequestParam Map<String, String> allParams) {
        Map<String, Object> result = vnPayService.processReturn(allParams);
        return ResponseEntity.ok(result);
    }

    /**
     * IPN: máy chủ VNPay gọi trực tiếp (server-to-server) để báo kết quả.
     * Phải trả JSON {RspCode, Message}; endpoint này cần được permitAll trong SecurityConfig.
     */
    @GetMapping("/vnpay-ipn")
    public Map<String, String> vnpayIpn(@RequestParam Map<String, String> allParams) {
        try {
            VNPayOutcome outcome = vnPayService.confirmPayment(allParams);
            return Map.of("RspCode", outcome.rspCode(), "Message", outcome.message());
        } catch (Exception ex) {
            log.error("VNPay IPN lỗi", ex);
            return Map.of("RspCode", "99", "Message", "Unknown error");
        }
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentRepository.findAllByOrderByPaymentTimeDesc());
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        String ip = (forwarded != null && !forwarded.isBlank())
                ? forwarded.split(",")[0].trim()
                : request.getRemoteAddr();
        // IPv6 (vd 0:0:0:0:0:0:0:1) -> dùng 127.0.0.1 cho VNPay sandbox
        if (ip == null || ip.isBlank() || ip.contains(":")) {
            return "127.0.0.1";
        }
        return ip;
    }
}