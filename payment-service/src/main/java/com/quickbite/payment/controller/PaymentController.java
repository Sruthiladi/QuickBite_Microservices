package com.quickbite.payment.controller;

import com.quickbite.payment.entity.Payment;
import com.quickbite.payment.service.PaymentService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    // Process payment
    @PostMapping
    public Payment processPayment(
            @RequestBody Payment payment) {

        return paymentService.processPayment(payment);
    }

    // Get payment by ID
    @GetMapping("/{id}")
    public Payment getPayment(
            @PathVariable Long id) {

        return paymentService.getPaymentById(id);
    }

    // Get payment for an order
    @GetMapping("/order/{orderId}")
    public Payment getPaymentByOrder(
            @PathVariable Long orderId) {

        return paymentService.getPaymentByOrderId(
                orderId
        );
    }

    // Get all payments
    @GetMapping
    public List<Payment> getAllPayments() {

        return paymentService.getAllPayments();
    }
}