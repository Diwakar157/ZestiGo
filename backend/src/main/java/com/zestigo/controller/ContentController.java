package com.zestigo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/content")
public class ContentController {

    @GetMapping("/testimonials")
    public ResponseEntity<List<Map<String, String>>> getTestimonials() {
        List<Map<String, String>> testimonials = Arrays.asList(
            Map.of(
                "name", "Aarav S.",
                "text", "Order tracking from acceptance to doorstep delivery is fast and transparent.",
                "role", "Bengaluru"
            ),
            Map.of(
                "name", "Sneha M.",
                "text", "Checkout, Razorpay payments, and one-tap reordering work seamlessly every time.",
                "role", "Mumbai"
            ),
            Map.of(
                "name", "Rohan K.",
                "text", "Live delivery partner updates keep me informed at every stage of my order.",
                "role", "Delhi"
            )
        );
        return ResponseEntity.ok(testimonials);
    }

    @GetMapping("/faqs")
    public ResponseEntity<List<Map<String, String>>> getFaqs() {
        List<Map<String, String>> faqs = Arrays.asList(
            Map.of(
                "q", "How do I track my order?",
                "a", "Open the Orders page to see a live status timeline from kitchen acceptance to delivery."
            ),
            Map.of(
                "q", "How do I apply a coupon?",
                "a", "Enter your coupon code in the cart summary and tap Apply before checking out."
            ),
            Map.of(
                "q", "What payment methods are supported?",
                "a", "We accept credit/debit cards, UPI, net banking, the Zestigo Wallet, and cash on delivery."
            ),
            Map.of(
                "q", "How can I reorder a past order?",
                "a", "Open My Orders or an order detail page and click Reorder to load those items back into your cart."
            )
        );
        return ResponseEntity.ok(faqs);
    }
}
