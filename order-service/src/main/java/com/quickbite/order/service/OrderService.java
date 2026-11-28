package com.quickbite.order.service;

import com.quickbite.order.client.PaymentClient;
import com.quickbite.order.dto.PaymentRequest;
import com.quickbite.order.dto.PaymentResponse;
import com.quickbite.order.entity.Order;
import com.quickbite.order.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentClient paymentClient;

    public OrderService(OrderRepository orderRepository,
                        PaymentClient paymentClient) {
        this.orderRepository = orderRepository;
        this.paymentClient = paymentClient;
    }

    public Order createOrder(Order order) {

        // Initially place the order
        order.setStatus("PLACED");

        // Save order first
        Order savedOrder = orderRepository.save(order);

        try {

            // Create payment request
            PaymentRequest paymentRequest =
                    new PaymentRequest(
                            savedOrder.getOrderId(),
                            savedOrder.getTotalAmount(),
                            "PENDING"
                    );

            // Call Payment Service
            PaymentResponse paymentResponse =
                    paymentClient.makePayment(paymentRequest);

            if (paymentResponse != null &&
                    "SUCCESS".equalsIgnoreCase(
                            paymentResponse.getPaymentStatus())) {

                savedOrder.setStatus("CONFIRMED");

            } else {
                savedOrder.setStatus("PAYMENT_FAILED");
            }
        } catch (Exception e) {
            System.err.println("Payment failed for Order ID: "
                    + savedOrder.getOrderId());

            e.printStackTrace();

            savedOrder.setStatus("PAYMENT_FAILED");
        }
        return orderRepository.save(savedOrder);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));
    }

    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<Order> getOrdersByRestaurant(Long restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }

    public Order updateStatus(Long id, String status) {

        Order order = getOrderById(id);

        order.setStatus(status);

        return orderRepository.save(order);
    }
}