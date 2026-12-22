package com.medifind.delivery;

import java.time.LocalDateTime;

public class DeliveryAssignmentResponse {

    private Long assignmentId;
    private Long orderPharmacyId;
    private Long orderId;
    private Long pharmacyId;
    private String pharmacyName;

    private Long deliveryAgentId;
    private String deliveryAgentName;

    private DeliveryStatus status;
    private Double distanceKm;
    private LocalDateTime assignedAt;

    public DeliveryAssignmentResponse(
            Long assignmentId,
            Long orderPharmacyId,
            Long orderId,
            Long pharmacyId,
            String pharmacyName,
            Long deliveryAgentId,
            String deliveryAgentName,
            DeliveryStatus status,
            Double distanceKm,
            LocalDateTime assignedAt
    ) {
        this.assignmentId = assignmentId;
        this.orderPharmacyId = orderPharmacyId;
        this.orderId = orderId;
        this.pharmacyId = pharmacyId;
        this.pharmacyName = pharmacyName;
        this.deliveryAgentId = deliveryAgentId;
        this.deliveryAgentName = deliveryAgentName;
        this.status = status;
        this.distanceKm = distanceKm;
        this.assignedAt = assignedAt;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public Long getOrderPharmacyId() {
        return orderPharmacyId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getPharmacyId() {
        return pharmacyId;
    }

    public String getPharmacyName() {
        return pharmacyName;
    }

    public Long getDeliveryAgentId() {
        return deliveryAgentId;
    }

    public String getDeliveryAgentName() {
        return deliveryAgentName;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }
}