package com.medifind.search.algorithm;

import java.math.BigDecimal;
import java.util.List;

public class PharmacyMatchItem {

    private Long pharmacyId;
    private String pharmacyName;
    private String address;
    private String city;

    private Double distanceKm;

    private BigDecimal totalPrice;

    private List<MatchedMedicineItem> medicines;

    public PharmacyMatchItem(
            Long pharmacyId,
            String pharmacyName,
            String address,
            String city,
            Double distanceKm,
            BigDecimal totalPrice,
            List<MatchedMedicineItem> medicines
    ) {
        this.pharmacyId = pharmacyId;
        this.pharmacyName = pharmacyName;
        this.address = address;
        this.city = city;
        this.distanceKm = distanceKm;
        this.totalPrice = totalPrice;
        this.medicines = medicines;
    }

    public Long getPharmacyId() {
        return pharmacyId;
    }

    public String getPharmacyName() {
        return pharmacyName;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public List<MatchedMedicineItem> getMedicines() {
        return medicines;
    }
}