package com.medifind.admin;

import com.medifind.order.OrderStatus;
import jakarta.validation.constraints.NotNull;

public class AdminOrderStatusRequest {

    @NotNull(message = "Order status is required")
    private OrderStatus status;

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}