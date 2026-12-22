package com.medifind.pricing;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

public class DeliveryPriceRequest {

    @NotNull
    @DecimalMin("0.0")
    private Double distanceKm;

    @NotNull
    @DecimalMin("0.0")
    private Double durationMinutes;

    @NotNull
    @Min(1)
    private Integer pickupCount;

    @NotNull
    @Min(1)
    private Integer agentCount;

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public Double getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Double durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getPickupCount() {
        return pickupCount;
    }

    public void setPickupCount(Integer pickupCount) {
        this.pickupCount = pickupCount;
    }

    public Integer getAgentCount() {
        return agentCount;
    }

    public void setAgentCount(Integer agentCount) {
        this.agentCount = agentCount;
    }
}
