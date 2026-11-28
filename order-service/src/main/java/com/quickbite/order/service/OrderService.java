
package com.quickbite.order.service;

import com.quickbite.order.client.PaymentClient;
import com.quickbite.order.dto.PaymentRequest;
import com.quickbite.order.dto.PaymentResponse;
import com.quickbite.order.entity.Order;
import com.quickbite.order.entity.OrderStatusHistory;
import com.quickbite.order.enums.OrderStatus;
import com.quickbite.order.repository.OrderRepository;
import com.quickbite.order.repository.OrderStatusHistoryRepository;

import org.springframework.stereotype.Service;
import com.quickbite.order.dto.OrderTrackingResponse;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentClient paymentClient;
    private final OrderStatusHistoryRepository historyRepository;

    public OrderService(
            OrderRepository orderRepository,
            PaymentClient paymentClient,
            OrderStatusHistoryRepository historyRepository) {

        this.orderRepository = orderRepository;
        this.paymentClient = paymentClient;
        this.historyRepository = historyRepository;
    }

    // Save every status change in history
    private void saveStatusHistory(Long orderId, String status) {

        OrderStatusHistory history =
                new OrderStatusHistory(orderId, status);

        historyRepository.save(history);
    }

    // Create order and process payment
    public Order createOrder(Order order) {

        order.setStatus(OrderStatus.PLACED.name());

        Order savedOrder = orderRepository.save(order);

        // Record initial status
        saveStatusHistory(
                savedOrder.getOrderId(),
                OrderStatus.PLACED.name()
        );

        try {

            PaymentRequest paymentRequest = new PaymentRequest(
                    savedOrder.getOrderId(),
                    savedOrder.getTotalAmount(),
                    "PENDING"
            );

            PaymentResponse paymentResponse =
                    paymentClient.makePayment(paymentRequest);

            if (paymentResponse != null &&
                    "SUCCESS".equalsIgnoreCase(
                            paymentResponse.getPaymentStatus())) {

                savedOrder.setStatus(OrderStatus.CONFIRMED.name());

            } else {

                savedOrder.setStatus(
                        OrderStatus.PAYMENT_FAILED.name()
                );
            }

        } catch (Exception e) {

            System.err.println(
                    "Payment failed for Order ID: "
                            + savedOrder.getOrderId()
            );

            e.printStackTrace();

            savedOrder.setStatus(
                    OrderStatus.PAYMENT_FAILED.name()
            );
        }

        Order updatedOrder = orderRepository.save(savedOrder);

        // Record payment result
        saveStatusHistory(
                updatedOrder.getOrderId(),
                updatedOrder.getStatus()
        );

        return updatedOrder;
    }

    // Get all orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get order by ID
    public Order getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(
                        () -> new RuntimeException("Order not found")
                );
    }
 // Get order tracking details
    public OrderTrackingResponse getOrderTracking(Long orderId) {

        Order order = getOrderById(orderId);

        List<OrderStatusHistory> history =
                historyRepository.findByOrderIdOrderByUpdatedAtAsc(orderId);

        return new OrderTrackingResponse(
                order.getOrderId(),
                order.getStatus(),
                history
        );
    }
    // Get orders by user
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    // Get orders by restaurant
    public List<Order> getOrdersByRestaurant(Long restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }

    // Update order status
    public Order updateStatus(Long id, String status) {

        Order order = getOrderById(id);

        OrderStatus currentStatus =
                OrderStatus.valueOf(order.getStatus().toUpperCase());

        OrderStatus newStatus;

        try {
            newStatus = OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new IllegalStateException(
                    "Invalid status transition from "
                            + currentStatus + " to " + newStatus
            );
        }

        order.setStatus(newStatus.name());

        Order updatedOrder = orderRepository.save(order);

        // Record new status
        saveStatusHistory(id, newStatus.name());

        return updatedOrder;
    }

    // Validate status transitions
    private boolean isValidTransition(
            OrderStatus current,
            OrderStatus next) {

        switch (current) {

            case PLACED:
                return next == OrderStatus.CONFIRMED
                        || next == OrderStatus.PAYMENT_FAILED
                        || next == OrderStatus.CANCELLED;

            case CONFIRMED:
                return next == OrderStatus.ACCEPTED
                        || next == OrderStatus.REJECTED
                        || next == OrderStatus.CANCELLED;

            case ACCEPTED:
                return next == OrderStatus.PREPARING
                        || next == OrderStatus.REJECTED
                        || next == OrderStatus.CANCELLED;

            case PREPARING:
                return next == OrderStatus.READY_FOR_PICKUP
                        || next == OrderStatus.CANCELLED;

            case READY_FOR_PICKUP:
                return next == OrderStatus.OUT_FOR_DELIVERY
                        || next == OrderStatus.CANCELLED;

            case OUT_FOR_DELIVERY:
                return next == OrderStatus.DELIVERED;

            default:
                return false;
        }
    }
}
