package com.medifind.search.algorithm;

import java.math.BigDecimal;

public class MatchedMedicineItem {

    private Long medicineId;
    private String medicineName;
    private Integer requestedQuantity;
    private Integer allocatedQuantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    public MatchedMedicineItem(
            Long medicineId,
            String medicineName,
            Integer requestedQuantity,
            Integer allocatedQuantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.requestedQuantity = requestedQuantity;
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

    public Integer getRequestedQuantity() {
        return requestedQuantity;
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