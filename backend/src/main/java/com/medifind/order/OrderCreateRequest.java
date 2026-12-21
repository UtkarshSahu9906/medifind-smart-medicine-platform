package com.medifind.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OrderCreateRequest {

    @NotEmpty(message = "At least one medicine is required")
    @Valid
    private List<OrderMedicineRequest> medicines;

    @NotBlank(message = "Delivery address is required")
    @Size(max = 255, message = "Delivery address cannot exceed 255 characters")
    private String deliveryAddress;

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

    public static class OrderMedicineRequest {

        @NotNull(message = "Medicine ID is required")
        @Positive(message = "Medicine ID must be positive")
        private Long medicineId;

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        private Integer quantity;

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
    }
}