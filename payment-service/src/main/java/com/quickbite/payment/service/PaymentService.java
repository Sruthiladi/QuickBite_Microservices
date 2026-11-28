package com.quickbite.payment.service;

import com.quickbite.payment.entity.Payment;
import com.quickbite.payment.repository.PaymentRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(
            PaymentRepository paymentRepository) {

        this.paymentRepository = paymentRepository;
    }

    // Process payment
    public Payment processPayment(Payment payment) {

        // For our prototype, payment is automatically successful
        payment.setPaymentStatus("SUCCESS");

        return paymentRepository.save(payment);
    }

    // Get payment by ID
    public Payment getPaymentById(Long id) {

        return paymentRepository.findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Payment not found"
                        )
                );
    }

    // Get payment by order ID
    public Payment getPaymentByOrderId(Long orderId) {

        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Payment not found for order"
                        )
                );
    }

    // Get all payments
    public List<Payment> getAllPayments() {

        return paymentRepository.findAll();
    }
}