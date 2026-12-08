package com.sporthub.service;

import com.sporthub.dto.notification.InvoiceNotification;
import com.sporthub.entity.Appointment;
import com.sporthub.entity.Payment;
import com.sporthub.repository.AppointmentRepository;
import com.sporthub.repository.PaymentRepository;
import com.sporthub.util.VNPayUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class VNPayService {

    @Value("${vnpay.tmn-code:CGXZLS0Z}")
    private String vnpTmnCode;

    @Value("${vnpay.hash-secret:XNBCJFAKAZQSGTARRLGCHVZWCIOIGSHN}")
    private String vnpHashSecret;

    @Value("${vnpay.pay-url:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}")
    private String vnpPayUrl;

    @Value("${vnpay.return-url:http://localhost:5173/vnpay-return}")
    private String vnpReturnUrl;

    private final AppointmentRepository appointmentRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationServiceClient notificationServiceClient;

    /**
     * Kết quả xử lý một callback từ VNPay.
     *
     * @param rspCode        mã trả cho VNPay (00, 01, 02, 04, 97, 99)
     * @param message        thông điệp trả cho VNPay
     * @param validSignature chữ ký hợp lệ hay không
     * @param paid           giao dịch này đã thanh toán thành công (đã ghi nhận SUCCESS)
     * @param payment        bản ghi thanh toán tìm được (có thể null)
     */
    public record VNPayOutcome(String rspCode, String message, boolean validSignature,
                               boolean paid, Payment payment) {}

    // =====================================================================
    // 1. Tạo URL thanh toán + ghi nhận giao dịch PENDING
    // =====================================================================
    @Transactional
    public String createPaymentUrl(Long appointmentId, String ipAddress) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch hẹn ID: " + appointmentId));

        if ("PAID".equals(appointment.getPaymentStatus())) {
            throw new IllegalStateException("Lịch hẹn này đã được thanh toán");
        }
        if ("CANCELLED".equals(appointment.getStatus())) {
            throw new IllegalStateException("Lịch hẹn đã bị hủy, không thể thanh toán");
        }
        BigDecimal total = appointment.getTotalAmount();
        if (total == null || total.signum() <= 0) {
            throw new IllegalStateException("Số tiền thanh toán không hợp lệ");
        }

        long amount = total.multiply(BigDecimal.valueOf(100)).longValue();
        String txnRef = appointment.getAppointmentCode() + "_" + System.currentTimeMillis();
        String orderInfo = "Thanh toan lich kham thu y " + appointment.getAppointmentCode();

        Map<String, String> vnpParams = new HashMap<>();
        vnpParams.put("vnp_Version", "2.1.0");
        vnpParams.put("vnp_Command", "pay");
        vnpParams.put("vnp_TmnCode", vnpTmnCode);
        vnpParams.put("vnp_Amount", String.valueOf(amount));
        vnpParams.put("vnp_CurrCode", "VND");
        vnpParams.put("vnp_TxnRef", txnRef);
        vnpParams.put("vnp_OrderInfo", orderInfo);
        vnpParams.put("vnp_OrderType", "other");
        vnpParams.put("vnp_Locale", "vn");
        vnpParams.put("vnp_ReturnUrl", vnpReturnUrl);
        vnpParams.put("vnp_IpAddr", (ipAddress != null && !ipAddress.isBlank()) ? ipAddress : "127.0.0.1");

        // VNPay dùng giờ Việt Nam (GMT+7). Lưu ý "Etc/GMT+7" thực ra là UTC-7 nên không dùng.
        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        formatter.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        vnpParams.put("vnp_CreateDate", formatter.format(cld.getTime()));
        cld.add(Calendar.MINUTE, 15);
        vnpParams.put("vnp_ExpireDate", formatter.format(cld.getTime()));

        // Ghi nhận giao dịch PENDING để callback sau này đối chiếu
        Payment pending = new Payment();
        pending.setAppointment(appointment);
        pending.setAmount(total);
        pending.setPaymentMethod("VNPAY");
        pending.setTxnRef(txnRef);
        pending.setOrderInfo(orderInfo);
        pending.setStatus("PENDING");
        pending.setPaymentTime(LocalDateTime.now());
        paymentRepository.save(pending);

        String secureHash = VNPayUtil.hashAllFields(vnpParams, vnpHashSecret);
        return vnpPayUrl + "?" + VNPayUtil.buildQuery(vnpParams) + "&vnp_SecureHash=" + secureHash;
    }

    // =====================================================================
    // 2. Xử lý callback (dùng chung cho Return URL và IPN)
    // =====================================================================
    @Transactional
    public VNPayOutcome confirmPayment(Map<String, String> params) {
        // (1) Chữ ký
        if (!VNPayUtil.verifySignature(params, vnpHashSecret)) {
            log.warn("VNPay: sai chữ ký, txnRef={}", params.get("vnp_TxnRef"));
            return new VNPayOutcome("97", "Invalid signature", false, false, null);
        }

        // (2) Tìm giao dịch (khóa dòng để tránh xử lý song song)
        String txnRef = params.get("vnp_TxnRef");
        if (txnRef == null || txnRef.isBlank()) {
            return new VNPayOutcome("01", "Order not found", true, false, null);
        }
        Payment payment = paymentRepository.findByTxnRefForUpdate(txnRef).orElse(null);
        if (payment == null) {
            log.warn("VNPay: không tìm thấy giao dịch txnRef={}", txnRef);
            return new VNPayOutcome("01", "Order not found", true, false, null);
        }

        // (3) Merchant code
        if (!vnpTmnCode.equals(params.get("vnp_TmnCode"))) {
            log.warn("VNPay: sai TmnCode, txnRef={}", txnRef);
            return new VNPayOutcome("99", "Invalid merchant", true, false, payment);
        }

        // (4) Số tiền phải khớp cả giao dịch lẫn lịch hẹn
        BigDecimal paidAmount = parseAmount(params.get("vnp_Amount"));
        Appointment appointment = payment.getAppointment();
        if (paidAmount == null
                || payment.getAmount().compareTo(paidAmount) != 0
                || appointment.getTotalAmount().compareTo(paidAmount) != 0) {
            log.warn("VNPay: số tiền không khớp, txnRef={}, vnp_Amount={}", txnRef, params.get("vnp_Amount"));
            return new VNPayOutcome("04", "Invalid amount", true, false, payment);
        }

        // (5) Chống xử lý trùng: chỉ giao dịch PENDING mới được cập nhật
        if (!"PENDING".equals(payment.getStatus())) {
            return new VNPayOutcome("02", "Order already confirmed", true,
                    "SUCCESS".equals(payment.getStatus()), payment);
        }

        String transactionNo = params.get("vnp_TransactionNo");
        String transactionStatus = params.get("vnp_TransactionStatus");
        boolean success = "00".equals(params.get("vnp_ResponseCode"))
                && (transactionStatus == null || "00".equals(transactionStatus));

        // Mã giao dịch VNPay đã được ghi nhận thành công ở bản ghi khác -> trùng
        if (success && transactionNo != null
                && paymentRepository.existsByTransactionNoAndStatus(transactionNo, "SUCCESS")) {
            log.warn("VNPay: mã giao dịch trùng transactionNo={}", transactionNo);
            return new VNPayOutcome("02", "Order already confirmed", true, false, payment);
        }

        // (6) Cập nhật kết quả
        payment.setTransactionNo(transactionNo);
        payment.setBankCode(params.get("vnp_BankCode"));
        payment.setStatus(success ? "SUCCESS" : "FAILED");
        payment.setPaymentTime(LocalDateTime.now());
        paymentRepository.save(payment);

        if (success) {
            if ("PAID".equals(appointment.getPaymentStatus())) {
                log.warn("VNPay: lịch hẹn {} đã PAID trước đó nhưng nhận thêm giao dịch {}",
                        appointment.getAppointmentCode(), txnRef);
            }
            appointment.setPaymentStatus("PAID");
            if ("PENDING".equals(appointment.getStatus())) {
                appointment.setStatus("CONFIRMED");
            }
            appointmentRepository.save(appointment);

            try {
                sendInvoiceNotification(appointment, payment);
            } catch (Exception ex) {
                log.warn("Không thể gửi yêu cầu email hóa đơn: {}", ex.getMessage());
            }
        }

        // RspCode 00 = merchant đã ghi nhận kết quả (kể cả khi khách hủy/thất bại)
        return new VNPayOutcome("00", "Confirm Success", true, success, payment);
    }

    // =====================================================================
    // 3. Return URL: trả dữ liệu cho frontend hiển thị
    // =====================================================================
    @Transactional
    public Map<String, Object> processReturn(Map<String, String> params) {
        VNPayOutcome outcome = confirmPayment(params);

        Map<String, Object> result = new HashMap<>();
        result.put("isValid", outcome.validSignature());
        result.put("isSuccess", outcome.paid());
        result.put("rspCode", outcome.rspCode());
        result.put("message", outcome.message());
        result.put("responseCode", params.get("vnp_ResponseCode"));
        result.put("transactionNo", params.get("vnp_TransactionNo"));
        result.put("bankCode", params.get("vnp_BankCode"));

        if (outcome.payment() != null) {
            result.put("appointmentCode", outcome.payment().getAppointment().getAppointmentCode());
            result.put("amount", outcome.payment().getAmount());
        } else {
            String txnRef = params.get("vnp_TxnRef");
            String code = (txnRef != null && txnRef.contains("_")) ? txnRef.split("_")[0] : txnRef;
            BigDecimal amount = parseAmount(params.get("vnp_Amount"));
            result.put("appointmentCode", code);
            result.put("amount", amount != null ? amount : BigDecimal.ZERO);
        }

        return result;
    }

    private void sendInvoiceNotification(Appointment appointment, Payment payment) {
        if (appointment.getCustomer() == null || appointment.getCustomer().getEmail() == null) {
            return;
        }
        try {
            String customerName = appointment.getCustomer().getProfile() != null
                    ? appointment.getCustomer().getProfile().getFullName()
                    : appointment.getCustomer().getUsername();
            notificationServiceClient.sendInvoice(InvoiceNotification.builder()
                    .recipientEmail(appointment.getCustomer().getEmail())
                    .customerName(customerName)
                    .appointmentCode(appointment.getAppointmentCode())
                    .amount(payment.getAmount())
                    .paymentMethod(payment.getPaymentMethod())
                    .bankCode(payment.getBankCode())
                    .transactionNo(payment.getTransactionNo())
                    .paymentTime(payment.getPaymentTime())
                    .status(payment.getStatus())
                    .build());
        } catch (Exception ex) {
            log.warn("Không thể gửi yêu cầu email hóa đơn: {}", ex.getMessage());
        }
    }

    private BigDecimal parseAmount(String vnpAmount) {
        if (vnpAmount == null || vnpAmount.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(vnpAmount).divide(BigDecimal.valueOf(100));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
