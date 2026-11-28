
package com.quickbite.order.dto;

import com.quickbite.order.entity.OrderStatusHistory;
import java.util.List;

public class OrderTrackingResponse {

    private Long orderId;
    private String currentStatus;
    private List<OrderStatusHistory> statusHistory;

    public OrderTrackingResponse() {
    }

    public OrderTrackingResponse(
            Long orderId,
            String currentStatus,
            List<OrderStatusHistory> statusHistory) {

        this.orderId = orderId;
        this.currentStatus = currentStatus;
        this.statusHistory = statusHistory;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public List<OrderStatusHistory> getStatusHistory() {
        return statusHistory;
    }

    public void setStatusHistory(
            List<OrderStatusHistory> statusHistory) {
        this.statusHistory = statusHistory;
    }
}
