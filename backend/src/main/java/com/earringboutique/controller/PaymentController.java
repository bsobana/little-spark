package com.earringboutique.controller;

import com.earringboutique.service.OrderService;
import com.earringboutique.service.PaymentSignatureService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:4200")
public class PaymentController {
    private final OrderService orderService;
    private final PaymentSignatureService signatureService;
    private final ObjectMapper objectMapper;

    public PaymentController(OrderService orderService, PaymentSignatureService signatureService,
                              ObjectMapper objectMapper) {
        this.orderService = orderService;
        this.signatureService = signatureService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/config")
    public Map<String, String> config() {
        return Collections.singletonMap("keyId", orderService.getPublicKeyId());
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(
            @RequestHeader("X-Razorpay-Signature") String signature,
            @RequestBody String payload) {
        if (!signatureService.verifyWebhookSignature(payload, signature)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid webhook signature.");
        }
        try {
            JsonNode root = objectMapper.readTree(payload);
            String event = root.path("event").asText();
            JsonNode payment = root.path("payload").path("payment").path("entity");
            String paymentId = payment.path("id").asText(null);
            String razorpayOrderId = payment.path("order_id").asText(null);
            String status = payment.path("status").asText();
            if (razorpayOrderId == null || razorpayOrderId.isBlank()) {
                return ResponseEntity.ok().build();
            }
            orderService.handleWebhook(event, paymentId, razorpayOrderId, status);
            return ResponseEntity.ok().build();
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid webhook payload.", exception);
        }
    }
}
