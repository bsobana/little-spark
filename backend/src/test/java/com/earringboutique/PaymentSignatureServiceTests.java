package com.earringboutique;

import com.earringboutique.service.PaymentSignatureService;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentSignatureServiceTests {
    private final PaymentSignatureService service =
            new PaymentSignatureService("test_key_secret", "test_webhook_secret");

    @Test
    void verifiesRazorpayPaymentSignature() throws Exception {
        String signature = hmac("order_123|pay_456", "test_key_secret");

        assertTrue(service.verifyPaymentSignature("order_123", "pay_456", signature));
        assertFalse(service.verifyPaymentSignature("order_123", "pay_456", "invalid"));
    }

    @Test
    void verifiesRazorpayWebhookSignature() throws Exception {
        String payload = "{\"event\":\"payment.captured\"}";
        String signature = hmac(payload, "test_webhook_secret");

        assertTrue(service.verifyWebhookSignature(payload, signature));
        assertFalse(service.verifyWebhookSignature(payload + " ", signature));
    }

    private String hmac(String payload, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] result = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder(result.length * 2);
        for (byte value : result) {
            hex.append(String.format("%02x", value));
        }
        return hex.toString();
    }
}
