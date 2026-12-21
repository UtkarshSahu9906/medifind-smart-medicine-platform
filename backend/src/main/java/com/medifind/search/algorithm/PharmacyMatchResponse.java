package com.medifind.search.algorithm;

import java.math.BigDecimal;
import java.util.List;

public class PharmacyMatchResponse {

    private boolean fullyAvailable;

    private Integer totalPharmacies;

    private BigDecimal totalMedicineCost;

    private List<PharmacyMatchItem> pharmacies;

    private List<MedicineMatchSummary> medicineSummary;

    public PharmacyMatchResponse(
            boolean fullyAvailable,
            Integer totalPharmacies,
            BigDecimal totalMedicineCost,
            List<PharmacyMatchItem> pharmacies,
            List<MedicineMatchSummary> medicineSummary
    ) {
        this.fullyAvailable = fullyAvailable;
        this.totalPharmacies = totalPharmacies;
        this.totalMedicineCost = totalMedicineCost;
        this.pharmacies = pharmacies;
        this.medicineSummary = medicineSummary;
    }

    public boolean isFullyAvailable() {
        return fullyAvailable;
    }

    public Integer getTotalPharmacies() {
        return totalPharmacies;
    }

    public BigDecimal getTotalMedicineCost() {
        return totalMedicineCost;
    }

    public List<PharmacyMatchItem> getPharmacies() {
        return pharmacies;
    }

    public List<MedicineMatchSummary> getMedicineSummary() {
        return medicineSummary;
    }
}