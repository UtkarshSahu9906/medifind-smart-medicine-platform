package com.medifind.delivery;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/delivery-assignments")
public class DeliveryStatusController {

    private final DeliveryStatusService deliveryStatusService;

    public DeliveryStatusController(
            DeliveryStatusService deliveryStatusService
    ) {
        this.deliveryStatusService = deliveryStatusService;
    }

    @PatchMapping("/{assignmentId}/status")
    public ResponseEntity<DeliveryStatus> updateStatus(
            @PathVariable Long assignmentId,
            @Valid @RequestBody DeliveryStatusUpdateRequest request
    ) {

        DeliveryStatus updatedStatus =
                deliveryStatusService.updateStatus(
                        assignmentId,
                        request.getStatus()
                );

        return ResponseEntity.ok(updatedStatus);
    }
}
