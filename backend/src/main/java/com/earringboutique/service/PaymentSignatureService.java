package com.earringboutique.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@Service
public class PaymentSignatureService {
    private final String keySecret;
    private final String webhookSecret;

    public PaymentSignatureService(
            @Value("${razorpay.key-secret:}") String keySecret,
            @Value("${razorpay.webhook-secret:}") String webhookSecret) {
        this.keySecret = keySecret;
        this.webhookSecret = webhookSecret;
    }

    public boolean verifyPaymentSignature(String razorpayOrderId, String razorpayPaymentId, String signature) {
        return verify(razorpayOrderId + "|" + razorpayPaymentId, signature, keySecret);
    }

    public boolean verifyWebhookSignature(String payload, String signature) {
        return verify(payload, signature, webhookSecret);
    }

    private boolean verify(String payload, String suppliedSignature, String secret) {
        if (secret == null || secret.isBlank() || suppliedSignature == null || suppliedSignature.isBlank()) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] expected = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            byte[] supplied = hexToBytes(suppliedSignature);
            if (expected.length != supplied.length) {
                return false;
            }
            int result = 0;
            for (int i = 0; i < expected.length; i++) {
                result |= expected[i] ^ supplied[i];
            }
            return result == 0;
        } catch (NoSuchAlgorithmException | InvalidKeyException | IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] hexToBytes(String value) {
        if (value.length() % 2 != 0) {
            throw new IllegalArgumentException("Invalid hexadecimal signature");
        }
        byte[] bytes = new byte[value.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int high = Character.digit(value.charAt(i * 2), 16);
            int low = Character.digit(value.charAt(i * 2 + 1), 16);
            if (high < 0 || low < 0) {
                throw new IllegalArgumentException("Invalid hexadecimal signature");
            }
            bytes[i] = (byte) ((high << 4) + low);
        }
        return bytes;
    }
}
