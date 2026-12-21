package com.medifind.search.algorithm;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.util.List;

public class PharmacyMatchRequest {

    @NotEmpty(message = "At least one medicine is required")
    @Valid
    private List<MedicineRequestItem> medicines;

    @NotNull(message = "Customer latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be at least -90")
    @DecimalMax(value = "90.0", message = "Latitude cannot exceed 90")
    private Double customerLatitude;

    @NotNull(message = "Customer longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be at least -180")
    @DecimalMax(value = "180.0", message = "Longitude cannot exceed 180")
    private Double customerLongitude;
    public PharmacyMatchRequest() {
    }

    public List<MedicineRequestItem> getMedicines() {
        return medicines;
    }

    public void setMedicines(List<MedicineRequestItem> medicines) {
        this.medicines = medicines;
    }

    public Double getCustomerLatitude() {
        return customerLatitude;
    }

    public void setCustomerLatitude(Double customerLatitude) {
        this.customerLatitude = customerLatitude;
    }

    public Double getCustomerLongitude() {
        return customerLongitude;
    }

    public void setCustomerLongitude(Double customerLongitude) {
        this.customerLongitude = customerLongitude;
    }
}