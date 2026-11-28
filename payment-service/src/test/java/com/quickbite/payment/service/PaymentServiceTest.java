
package com.quickbite.payment.service;

import com.quickbite.payment.entity.Payment;
import com.quickbite.payment.repository.PaymentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private Payment payment;

    @BeforeEach
    void setUp() {
        payment = new Payment(1L, 500.0, "PENDING");
        payment.setPaymentId(1L);
    }

    // 1. Test successful payment processing
    @Test
    void testProcessPayment() {

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.processPayment(payment);

        assertEquals("SUCCESS", result.getPaymentStatus());

        verify(paymentRepository, times(1)).save(payment);
    }

    // 2. Test getting payment by ID
    @Test
    void testGetPaymentById() {

        when(paymentRepository.findById(1L))
                .thenReturn(Optional.of(payment));

        Payment result = paymentService.getPaymentById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getPaymentId());
        assertEquals(500.0, result.getAmount());

        verify(paymentRepository).findById(1L);
    }

    // 3. Test payment not found by ID
    @Test
    void testGetPaymentByIdNotFound() {

        when(paymentRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.getPaymentById(1L)
        );

        assertEquals("Payment not found", exception.getMessage());
    }

    // 4. Test getting payment by order ID
    @Test
    void testGetPaymentByOrderId() {

        when(paymentRepository.findByOrderId(1L))
                .thenReturn(Optional.of(payment));

        Payment result = paymentService.getPaymentByOrderId(1L);

        assertNotNull(result);
        assertEquals(1L, result.getOrderId());
        assertEquals("PENDING", result.getPaymentStatus());

        verify(paymentRepository).findByOrderId(1L);
    }

    // 5. Test payment not found for order ID
    @Test
    void testGetPaymentByOrderIdNotFound() {

        when(paymentRepository.findByOrderId(1L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.getPaymentByOrderId(1L)
        );

        assertEquals(
                "Payment not found for order",
                exception.getMessage()
        );
    }

    // 6. Test getting all payments
    @Test
    void testGetAllPayments() {

        Payment payment2 =
                new Payment(2L, 750.0, "SUCCESS");

        List<Payment> payments =
                Arrays.asList(payment, payment2);

        when(paymentRepository.findAll())
                .thenReturn(payments);

        List<Payment> result = paymentService.getAllPayments();

        assertEquals(2, result.size());

        verify(paymentRepository).findAll();
    }
}
