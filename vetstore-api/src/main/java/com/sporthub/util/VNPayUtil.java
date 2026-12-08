package com.sporthub.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

public class VNPayUtil {

    public static String hmacSHA512(String key, String data) {
        try {
            if (key == null || data == null) {
                return "";
            }
            Mac hmac512 = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac512.init(secretKey);
            byte[] bytes = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(2 * bytes.length);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception ex) {
            return "";
        }
    }

    /** Chuỗi dùng để ký: sort theo tên, bỏ field rỗng, encode value. */
    public static String buildHashData(Map<String, String> fields) {
        return join(fields, false);
    }

    /** Query string gửi sang VNPay (key và value đều encode). */
    public static String buildQuery(Map<String, String> fields) {
        return join(fields, true);
    }

    public static String hashAllFields(Map<String, String> fields, String secretKey) {
        return hmacSHA512(secretKey, buildHashData(fields));
    }

    /**
     * Xác minh chữ ký VNPay gửi về (return URL hoặc IPN).
     * Chỉ lấy các tham số bắt đầu bằng "vnp_", bỏ vnp_SecureHash và vnp_SecureHashType.
     */
    public static boolean verifySignature(Map<String, String> params, String secretKey) {
        if (params == null) {
            return false;
        }
        String received = params.get("vnp_SecureHash");
        if (received == null || received.isBlank()) {
            return false;
        }
        Map<String, String> fields = new HashMap<>();
        for (Map.Entry<String, String> e : params.entrySet()) {
            String k = e.getKey();
            if (k != null && k.startsWith("vnp_")
                    && !k.equals("vnp_SecureHash")
                    && !k.equals("vnp_SecureHashType")) {
                fields.put(k, e.getValue());
            }
        }
        String calculated = hashAllFields(fields, secretKey);
        if (calculated.isEmpty()) {
            return false;
        }
        // So sánh hằng thời gian để tránh timing attack
        return MessageDigest.isEqual(
                calculated.toLowerCase().getBytes(StandardCharsets.UTF_8),
                received.toLowerCase().getBytes(StandardCharsets.UTF_8));
    }

    private static String join(Map<String, String> fields, boolean encodeKey) {
        List<String> names = new ArrayList<>(fields.keySet());
        Collections.sort(names);
        StringBuilder sb = new StringBuilder();
        for (String name : names) {
            String value = fields.get(name);
            if (value == null || value.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(encodeKey ? URLEncoder.encode(name, StandardCharsets.US_ASCII) : name)
              .append('=')
              .append(URLEncoder.encode(value, StandardCharsets.US_ASCII));
        }
        return sb.toString();
    }
}
