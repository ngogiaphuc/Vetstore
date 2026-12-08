package com.sporthub.service;

import com.sporthub.entity.Appointment;
import com.sporthub.entity.Payment;
import com.sporthub.entity.User;
import com.sporthub.repository.AppointmentRepository;
import com.sporthub.repository.PaymentRepository;
import com.sporthub.service.VNPayService.VNPayOutcome;
import com.sporthub.util.VNPayUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VNPayServiceTest {

    private static final String SECRET = "TEST_SECRET_KEY";
    private static final String TMN = "TESTTMN";
    private static final String TXN_REF = "APT001_1700000000000";

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private NotificationServiceClient notificationServiceClient;

    @InjectMocks
    private VNPayService vnPayService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(vnPayService, "vnpHashSecret", SECRET);
        ReflectionTestUtils.setField(vnPayService, "vnpTmnCode", TMN);
    }

    private Payment pendingPayment(String total) {
        Appointment appointment = new Appointment();
        appointment.setAppointmentCode("APT001");
        appointment.setTotalAmount(new BigDecimal(total));
        User customer = new User();
        customer.setUsername("customer");
        customer.setEmail("customer@example.com");
        appointment.setCustomer(customer);

        Payment payment = new Payment();
        payment.setAppointment(appointment);
        payment.setAmount(new BigDecimal(total));
        payment.setTxnRef(TXN_REF);
        payment.setStatus("PENDING");
        return payment;
    }

    /** Tạo tham số callback giống VNPay gửi về, đã ký đúng bằng SECRET. */
    private Map<String, String> signedParams(String vnpAmount, String responseCode) {
        Map<String, String> p = new HashMap<>();
        p.put("vnp_TmnCode", TMN);
        p.put("vnp_Amount", vnpAmount);
        p.put("vnp_TxnRef", TXN_REF);
        p.put("vnp_ResponseCode", responseCode);
        p.put("vnp_TransactionStatus", responseCode);
        p.put("vnp_TransactionNo", "14123456");
        p.put("vnp_BankCode", "NCB");
        p.put("vnp_OrderInfo", "Thanh toan lich kham thu y APT001");
        p.put("vnp_SecureHash", VNPayUtil.hashAllFields(p, SECRET));
        return p;
    }

    @Test
    void invalidSignature_isRejected_andNothingIsTouched() {
        Map<String, String> params = signedParams("15000000", "00");
        params.put("vnp_Amount", "100"); // sửa dữ liệu sau khi ký

        VNPayOutcome outcome = vnPayService.confirmPayment(params);

        assertEquals("97", outcome.rspCode());
        assertFalse(outcome.validSignature());
        assertFalse(outcome.paid());
        verifyNoInteractions(paymentRepository, appointmentRepository, notificationServiceClient);
    }

    @Test
    void unknownTxnRef_returns01() {
        when(paymentRepository.findByTxnRefForUpdate(TXN_REF)).thenReturn(Optional.empty());

        VNPayOutcome outcome = vnPayService.confirmPayment(signedParams("15000000", "00"));

        assertEquals("01", outcome.rspCode());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void amountMismatch_returns04_andPaymentStaysPending() {
        Payment payment = pendingPayment("150000");
        when(paymentRepository.findByTxnRefForUpdate(TXN_REF)).thenReturn(Optional.of(payment));

        // đã ký đúng nhưng chỉ trả 10.000 trong khi cần 150.000
        VNPayOutcome outcome = vnPayService.confirmPayment(signedParams("1000000", "00"));

        assertEquals("04", outcome.rspCode());
        assertEquals("PENDING", payment.getStatus());
        verify(paymentRepository, never()).save(any());
        verifyNoInteractions(notificationServiceClient);
    }

    @Test
    void successfulPayment_marksPaymentAndAppointmentPaid() {
        Payment payment = pendingPayment("150000");
        when(paymentRepository.findByTxnRefForUpdate(TXN_REF)).thenReturn(Optional.of(payment));

        VNPayOutcome outcome = vnPayService.confirmPayment(signedParams("15000000", "00"));

        assertEquals("00", outcome.rspCode());
        assertTrue(outcome.paid());
        assertEquals("SUCCESS", payment.getStatus());
        assertEquals("14123456", payment.getTransactionNo());
        assertEquals("NCB", payment.getBankCode());
        assertEquals("PAID", payment.getAppointment().getPaymentStatus());
        assertEquals("CONFIRMED", payment.getAppointment().getStatus());
        verify(paymentRepository).save(payment);
        verify(appointmentRepository).save(payment.getAppointment());
        verify(notificationServiceClient).sendInvoice(any());
    }

    @Test
    void failedPayment_marksFailed_andKeepsAppointmentUnpaid() {
        Payment payment = pendingPayment("150000");
        when(paymentRepository.findByTxnRefForUpdate(TXN_REF)).thenReturn(Optional.of(payment));

        // 24 = khách hủy giao dịch
        VNPayOutcome outcome = vnPayService.confirmPayment(signedParams("15000000", "24"));

        assertEquals("00", outcome.rspCode()); // vẫn "đã ghi nhận" với VNPay
        assertFalse(outcome.paid());
        assertEquals("FAILED", payment.getStatus());
        assertEquals("UNPAID", payment.getAppointment().getPaymentStatus());
        assertEquals("PENDING", payment.getAppointment().getStatus());
        verify(appointmentRepository, never()).save(any());
        verifyNoInteractions(notificationServiceClient);
    }

    @Test
    void replayedCallback_isNotProcessedTwice() {
        Payment payment = pendingPayment("150000");
        when(paymentRepository.findByTxnRefForUpdate(TXN_REF)).thenReturn(Optional.of(payment));
        Map<String, String> params = signedParams("15000000", "00");

        VNPayOutcome first = vnPayService.confirmPayment(params);
        VNPayOutcome second = vnPayService.confirmPayment(params);

        assertEquals("00", first.rspCode());
        assertEquals("02", second.rspCode());
        assertTrue(second.paid()); // trang kết quả vẫn báo thành công
        verify(paymentRepository, times(1)).save(any());
        verify(notificationServiceClient, times(1)).sendInvoice(any());
    }

    @Test
    void processReturn_exposesFieldsForFrontend() {
        Payment payment = pendingPayment("150000");
        when(paymentRepository.findByTxnRefForUpdate(TXN_REF)).thenReturn(Optional.of(payment));

        Map<String, Object> result = vnPayService.processReturn(signedParams("15000000", "00"));

        assertEquals(true, result.get("isValid"));
        assertEquals(true, result.get("isSuccess"));
        assertEquals("APT001", result.get("appointmentCode"));
        assertEquals("14123456", result.get("transactionNo"));
        assertEquals("NCB", result.get("bankCode"));
    }
}