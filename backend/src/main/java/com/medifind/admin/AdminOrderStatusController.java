package com.medifind.admin;

import com.medifind.order.OrderStatus;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderStatusController {

    private final AdminOrderStatusService orderStatusService;

    public AdminOrderStatusController(
            AdminOrderStatusService orderStatusService
    ) {
        this.orderStatusService = orderStatusService;
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderStatus> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody AdminOrderStatusRequest request
    ) {

        OrderStatus updatedStatus =
                orderStatusService.updateOrderStatus(
                        orderId,
                        request.getStatus()
                );

        return ResponseEntity.ok(updatedStatus);
    }
}