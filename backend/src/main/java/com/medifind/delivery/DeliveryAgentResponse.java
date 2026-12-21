
package com.medifind.delivery;

import java.time.LocalDateTime;

public class DeliveryAgentResponse {

    private Long id;
    private String fullName;
    private String phone;
    private Double latitude;
    private Double longitude;
    private Integer maxCapacity;
    private Integer currentLoad;
    private DeliveryStatus status;
    private LocalDateTime updatedAt;

    public DeliveryAgentResponse(
            Long id,
            String fullName,
            String phone,
            Double latitude,
            Double longitude,
            Integer maxCapacity,
            Integer currentLoad,
            DeliveryStatus status,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.latitude = latitude;
        this.longitude = longitude;
        this.maxCapacity = maxCapacity;
        this.currentLoad = currentLoad;
        this.status = status;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Integer getMaxCapacity() {
        return maxCapacity;
    }

    public Integer getCurrentLoad() {
        return currentLoad;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
