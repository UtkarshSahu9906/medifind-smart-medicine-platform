package com.medifind.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {

    private Long orderId;
    private String status;
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private LocalDateTime createdAt;
    private List<OrderPharmacyResponse> pharmacies;

    public OrderResponse(
            Long orderId,
            String status,
            BigDecimal totalAmount,
            String deliveryAddress,
            LocalDateTime createdAt,
            List<OrderPharmacyResponse> pharmacies
    ) {
        this.orderId = orderId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.deliveryAddress = deliveryAddress;
        this.createdAt = createdAt;
        this.pharmacies = pharmacies;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<OrderPharmacyResponse> getPharmacies() {
        return pharmacies;
    }

    public static class OrderPharmacyResponse {

        private Long pharmacyId;
        private String pharmacyName;
        private BigDecimal subtotal;
        private List<OrderMedicineResponse> medicines;

        public OrderPharmacyResponse(
                Long pharmacyId,
                String pharmacyName,
                BigDecimal subtotal,
                List<OrderMedicineResponse> medicines
        ) {
            this.pharmacyId = pharmacyId;
            this.pharmacyName = pharmacyName;
            this.subtotal = subtotal;
            this.medicines = medicines;
        }

        public Long getPharmacyId() {
            return pharmacyId;
        }

        public String getPharmacyName() {
            return pharmacyName;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }

        public List<OrderMedicineResponse> getMedicines() {
            return medicines;
        }
    }

    public static class OrderMedicineResponse {

        private Long medicineId;
        private String medicineName;
        private Integer allocatedQuantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;

        public OrderMedicineResponse(
                Long medicineId,
                String medicineName,
                Integer allocatedQuantity,
                BigDecimal unitPrice,
                BigDecimal subtotal
        ) {
            this.medicineId = medicineId;
            this.medicineName = medicineName;
            this.allocatedQuantity = allocatedQuantity;
            this.unitPrice = unitPrice;
            this.subtotal = subtotal;
        }

        public Long getMedicineId() {
            return medicineId;
        }

        public String getMedicineName() {
            return medicineName;
        }

        public Integer getAllocatedQuantity() {
            return allocatedQuantity;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }
    }
}