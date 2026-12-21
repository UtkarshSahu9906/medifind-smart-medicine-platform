package com.medifind.search.algorithm;

public class MedicineMatchSummary {

    private Long medicineId;

    private Integer requestedQuantity;

    private Integer allocatedQuantity;

    private Integer missingQuantity;

    public MedicineMatchSummary(
            Long medicineId,
            Integer requestedQuantity,
            Integer allocatedQuantity
    ) {
        this.medicineId = medicineId;
        this.requestedQuantity = requestedQuantity;
        this.allocatedQuantity = allocatedQuantity;
        this.missingQuantity = requestedQuantity - allocatedQuantity;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public Integer getRequestedQuantity() {
        return requestedQuantity;
    }

    public Integer getAllocatedQuantity() {
        return allocatedQuantity;
    }

    public Integer getMissingQuantity() {
        return missingQuantity;
    }
}