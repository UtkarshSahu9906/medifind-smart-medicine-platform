package com.medifind.search.algorithm;

import com.medifind.inventory.Inventory;
import com.medifind.pharmacy.Pharmacy;

import java.util.ArrayList;
import java.util.List;

public class PharmacyMatchCandidate {

    private Pharmacy pharmacy;

    private List<Inventory> availableInventory = new ArrayList<>();

    private Double distanceKm;

    public PharmacyMatchCandidate(Pharmacy pharmacy, Double distanceKm) {
        this.pharmacy = pharmacy;
        this.distanceKm = distanceKm;
    }

    public Pharmacy getPharmacy() {
        return pharmacy;
    }

    public List<Inventory> getAvailableInventory() {
        return availableInventory;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void addInventory(Inventory inventory) {
        availableInventory.add(inventory);
    }
}