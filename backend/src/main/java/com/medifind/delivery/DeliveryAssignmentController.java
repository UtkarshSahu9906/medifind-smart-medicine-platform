package com.medifind.delivery;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/delivery-assignments")
public class DeliveryAssignmentController {

    private final DeliveryAssignmentService assignmentService;

    public DeliveryAssignmentController(
            DeliveryAssignmentService assignmentService
    ) {
        this.assignmentService = assignmentService;
    }

    @PostMapping("/{orderPharmacyId}/assign")
    public ResponseEntity<DeliveryAssignmentResponse> assignAgent(
            @PathVariable Long orderPharmacyId
    ) {

        DeliveryAssignmentResponse response =
                assignmentService.assignAgent(orderPharmacyId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}