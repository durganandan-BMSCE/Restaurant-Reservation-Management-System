package com.restaurant.restaurant_backend.controller;

import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @PostMapping("/initiate-upi")
    public Map<String, Object> initiateUpi(@RequestBody Map<String, Object> req) {
        int amount = Integer.parseInt(req.getOrDefault("amount", 200).toString());
        String orderId = "ORD_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String upiId = "bellavista.dining@okicici";
        String upiUri = String.format(
                "upi://pay?pa=%s&pn=BellaVista%%20Restaurant&am=%d&cu=INR&tn=TableDeposit_%s",
                upiId, amount, orderId
        );
        String qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=180x180&data="
                + URLEncoder.encode(upiUri, StandardCharsets.UTF_8);

        return Map.of(
                "orderId", orderId,
                "upiId", upiId,
                "upiUri", upiUri,
                "qrUrl", qrUrl,
                "amount", amount
        );
    }

    @PostMapping("/confirm")
    public Map<String, Object> confirmPayment(@RequestBody Map<String, String> payload) {
        String method = payload.getOrDefault("method", "UPI_QR");
        String payerUpi = payload.getOrDefault("upiId", "guest@upi");
        String transactionId = "TXN_" + method + "_" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();

        return Map.of(
                "status", "PAID",
                "transactionId", transactionId,
                "method", method,
                "payerUpi", payerUpi,
                "paidAt", LocalDateTime.now().toString()
        );
    }
}