package com.sporthub.util;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VNPayUtilTest {

    private static final String SECRET = "TEST_SECRET_KEY";

    private Map<String, String> signed() {
        Map<String, String> p = new HashMap<>();
        p.put("vnp_Amount", "15000000");
        p.put("vnp_TxnRef", "APT001_1");
        p.put("vnp_OrderInfo", "Thanh toan lich kham thu y APT001");
        p.put("vnp_BankTranNo", ""); // field rỗng phải bị bỏ qua khi ký
        p.put("vnp_SecureHash", VNPayUtil.hashAllFields(p, SECRET));
        return p;
    }

    @Test
    void validSignature_isAccepted() {
        assertTrue(VNPayUtil.verifySignature(signed(), SECRET));
    }

    @Test
    void secureHashType_isIgnored() {
        Map<String, String> p = signed();
        p.put("vnp_SecureHashType", "HmacSHA512");
        assertTrue(VNPayUtil.verifySignature(p, SECRET));
    }

    @Test
    void nonVnpParams_areIgnored() {
        Map<String, String> p = signed();
        p.put("foo", "bar");
        assertTrue(VNPayUtil.verifySignature(p, SECRET));
    }

    @Test
    void tamperedData_isRejected() {
        Map<String, String> p = signed();
        p.put("vnp_Amount", "100");
        assertFalse(VNPayUtil.verifySignature(p, SECRET));
    }

    @Test
    void wrongSecret_isRejected() {
        assertFalse(VNPayUtil.verifySignature(signed(), "OTHER_SECRET"));
    }

    @Test
    void missingHash_isRejected() {
        Map<String, String> p = signed();
        p.remove("vnp_SecureHash");
        assertFalse(VNPayUtil.verifySignature(p, SECRET));
    }
}
