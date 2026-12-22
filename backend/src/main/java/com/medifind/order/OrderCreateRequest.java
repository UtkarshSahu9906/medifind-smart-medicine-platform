package com.medifind.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public class OrderCreateRequest {

    @NotEmpty(message = "At least one medicine is required")
    @Valid
    private List<OrderMedicineRequest> medicines;

    @NotBlank(message = "Delivery address is required")
    @Size(max = 255)
    private String deliveryAddress;

    @NotNull(message = "Delivery latitude is required")
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double deliveryLatitude;

    @NotNull(message = "Delivery longitude is required")
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double deliveryLongitude;

    public List<OrderMedicineRequest> getMedicines() {
        return medicines;
    }

    public void setMedicines(List<OrderMedicineRequest> medicines) {
        this.medicines = medicines;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public Double getDeliveryLatitude() {
        return deliveryLatitude;
    }

    public void setDeliveryLatitude(Double deliveryLatitude) {
        this.deliveryLatitude = deliveryLatitude;
    }

    public Double getDeliveryLongitude() {
        return deliveryLongitude;
    }

    public void setDeliveryLongitude(Double deliveryLongitude) {
        this.deliveryLongitude = deliveryLongitude;
    }

    public static class OrderMedicineRequest {

        @NotNull(message = "Medicine ID is required")
        @Positive(message = "Medicine ID must be positive")
        private Long medicineId;

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        private Integer quantity;

        private Long prescriptionId;

        public Long getMedicineId() {
            return medicineId;
        }

        public void setMedicineId(Long medicineId) {
            this.medicineId = medicineId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public Long getPrescriptionId() {
            return prescriptionId;
        }

        public void setPrescriptionId(Long prescriptionId) {
            this.prescriptionId = prescriptionId;
        }
    }
}
