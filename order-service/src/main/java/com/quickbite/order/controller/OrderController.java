package com.quickbite.order.controller;

import com.quickbite.order.entity.Order;
import com.quickbite.order.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.quickbite.order.dto.OrderTrackingResponse;
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public Order createOrder(@RequestBody Order order) {
        return orderService.createOrder(order);
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public Order getOrder(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    @GetMapping("/user/{userId}")
    public List<Order> getOrdersByUser(
            @PathVariable Long userId) {

        return orderService.getOrdersByUser(userId);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public List<Order> getOrdersByRestaurant(
            @PathVariable Long restaurantId) {

        return orderService.getOrdersByRestaurant(restaurantId);
    }
 // Get order tracking history
    @GetMapping("/{id}/tracking")
    public OrderTrackingResponse getOrderTracking(@PathVariable Long id) {
        return orderService.getOrderTracking(id);
    }
    @PutMapping("/{id}/status")
    public Order updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return orderService.updateStatus(id, status);
    }
}