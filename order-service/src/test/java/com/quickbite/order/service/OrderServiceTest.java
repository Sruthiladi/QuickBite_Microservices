
package com.quickbite.order.service;

import com.quickbite.order.client.PaymentClient;
import com.quickbite.order.dto.PaymentRequest;
import com.quickbite.order.dto.PaymentResponse;
import com.quickbite.order.entity.Order;
import com.quickbite.order.repository.OrderRepository;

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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PaymentClient paymentClient;

    @InjectMocks
    private OrderService orderService;

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order(1L, 1L, 500.0, "PLACED");
        order.setOrderId(1L);
    }

    // Test 1: Order created and payment successful
    @Test
    void testCreateOrderPaymentSuccess() {

        PaymentResponse response = createPaymentResponse("SUCCESS");

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(paymentClient.makePayment(any(PaymentRequest.class)))
                .thenReturn(response);

        Order result = orderService.createOrder(order);

        assertEquals("CONFIRMED", result.getStatus());

        verify(paymentClient).makePayment(any(PaymentRequest.class));
        verify(orderRepository, times(2)).save(order);
    }

    // Test 2: Order created but payment failed
    @Test
    void testCreateOrderPaymentFailed() {

        PaymentResponse response = createPaymentResponse("FAILED");

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(paymentClient.makePayment(any(PaymentRequest.class)))
                .thenReturn(response);

        Order result = orderService.createOrder(order);

        assertEquals("PAYMENT_FAILED", result.getStatus());

        verify(paymentClient).makePayment(any(PaymentRequest.class));
        verify(orderRepository, times(2)).save(order);
    }

    // Test 3: Payment Service throws an exception
    @Test
    void testCreateOrderPaymentException() {

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(paymentClient.makePayment(any(PaymentRequest.class)))
                .thenThrow(new RuntimeException("Payment Service unavailable"));

        Order result = orderService.createOrder(order);

        assertEquals("PAYMENT_FAILED", result.getStatus());

        verify(paymentClient).makePayment(any(PaymentRequest.class));
        verify(orderRepository, times(2)).save(order);
    }

    // Test 4: Get all orders
    @Test
    void testGetAllOrders() {

        List<Order> orders = Arrays.asList(
                order,
                new Order(2L, 1L, 300.0, "CONFIRMED")
        );

        when(orderRepository.findAll()).thenReturn(orders);

        List<Order> result = orderService.getAllOrders();

        assertEquals(2, result.size());

        verify(orderRepository).findAll();
    }

    // Test 5: Get order by ID
    @Test
    void testGetOrderById() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        Order result = orderService.getOrderById(1L);

        assertEquals(1L, result.getOrderId());
        assertEquals(500.0, result.getTotalAmount());

        verify(orderRepository).findById(1L);
    }

    // Test 6: Order not found
    @Test
    void testGetOrderByIdNotFound() {

        when(orderRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.getOrderById(99L)
        );

        assertEquals("Order not found", exception.getMessage());
    }

    // Test 7: Get orders by user ID
    @Test
    void testGetOrdersByUser() {

        when(orderRepository.findByUserId(1L))
                .thenReturn(List.of(order));

        List<Order> result = orderService.getOrdersByUser(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getUserId());

        verify(orderRepository).findByUserId(1L);
    }

    // Test 8: Get orders by restaurant ID
    @Test
    void testGetOrdersByRestaurant() {

        when(orderRepository.findByRestaurantId(1L))
                .thenReturn(List.of(order));

        List<Order> result =
                orderService.getOrdersByRestaurant(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getRestaurantId());

        verify(orderRepository).findByRestaurantId(1L);
    }

    // Test 9: Update order status
    @Test
    void testUpdateStatus() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(order))
                .thenReturn(order);

        Order result = orderService.updateStatus(1L, "ACCEPTED");

        assertEquals("ACCEPTED", result.getStatus());

        verify(orderRepository).save(order);
    }

    // Helper method to create PaymentResponse
    private PaymentResponse createPaymentResponse(String status) {

        PaymentResponse response = new PaymentResponse();
        response.setPaymentStatus(status);

        return response;
    }
}
