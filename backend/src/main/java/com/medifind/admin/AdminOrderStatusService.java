package com.medifind.admin;

import com.medifind.order.Order;
import com.medifind.order.OrderRepository;
import com.medifind.order.OrderStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminOrderStatusService {

    private final OrderRepository orderRepository;

    public AdminOrderStatusService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderStatus updateOrderStatus(
            Long orderId,
            OrderStatus newStatus
    ) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found")
                );

        OrderStatus currentStatus = order.getStatus();

        if (currentStatus == OrderStatus.DELIVERED
                || currentStatus == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Cannot update a completed or cancelled order"
            );
        }

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Order status is required"
            );
        }

        boolean validTransition = switch (currentStatus) {
            case PENDING ->
                    newStatus == OrderStatus.CONFIRMED
                            || newStatus == OrderStatus.CANCELLED;

            case CONFIRMED ->
                    newStatus == OrderStatus.PROCESSING
                            || newStatus == OrderStatus.CANCELLED;

            case PROCESSING ->
                    newStatus == OrderStatus.READY_FOR_PICKUP
                            || newStatus == OrderStatus.CANCELLED;

            case READY_FOR_PICKUP ->
                    newStatus == OrderStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY ->
                    newStatus == OrderStatus.DELIVERED;

            default -> false;
        };

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid order status transition: "
                            + currentStatus + " -> " + newStatus
            );
        }

        order.setStatus(newStatus);

        orderRepository.save(order);

        return newStatus;
    }
}