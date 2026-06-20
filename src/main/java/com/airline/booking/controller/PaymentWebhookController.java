package com.airline.booking.controller;

import com.airline.booking.singleton.PaymentManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments/webhook")
public class PaymentWebhookController {

    @PostMapping("/{provider}")
    public ResponseEntity<Void> handleWebhook(
            @PathVariable String provider,
            @RequestBody String payload) {
        
        PaymentManager.getInstance().handleWebhook(provider, payload);
        return ResponseEntity.ok().build();
    }
}
