package com.medifind.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class InventoryResponse implements java.io.Serializable {
    private Long id;
    private Long pharmacyId;
    private String pharmacyName;
    private Long medicineId;
    private String medicineName;
    private String genericName;
    private String strength;
    private String dosageForm;
    private Integer availableQuantity;
    private BigDecimal price;
    private boolean active;
    private LocalDateTime updatedAt;

    public InventoryResponse(
            Long id,
            Long pharmacyId,
            String pharmacyName,
            Long medicineId,
            String medicineName,
            String genericName,
            String strength,
            String dosageForm,
            Integer availableQuantity,
            BigDecimal price,
            boolean active,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.pharmacyId = pharmacyId;
        this.pharmacyName = pharmacyName;
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.genericName = genericName;
        this.strength = strength;
        this.dosageForm = dosageForm;
        this.availableQuantity = availableQuantity;
        this.price = price;
        this.active = active;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public Long getPharmacyId() { return pharmacyId; }
    public String getPharmacyName() { return pharmacyName; }
    public Long getMedicineId() { return medicineId; }
    public String getMedicineName() { return medicineName; }
    public String getGenericName() { return genericName; }
    public String getStrength() { return strength; }
    public String getDosageForm() { return dosageForm; }
    public Integer getAvailableQuantity() { return availableQuantity; }
    public BigDecimal getPrice() { return price; }
    public boolean isActive() { return active; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}