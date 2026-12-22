package com.medifind.search;

import java.math.BigDecimal;

public class MedicineSearchResponse implements java.io.Serializable {


    private Long medicineId;
    private String medicineName;
    private String genericName;
    private String brand;
    private String strength;
    private String dosageForm;
    private boolean prescriptionRequired;

    private Long pharmacyId;
    private String pharmacyName;
    private String address;
    private String city;

    private Integer availableQuantity;
    private BigDecimal price;

    public MedicineSearchResponse(
            Long medicineId,
            String medicineName,
            String genericName,
            String brand,
            String strength,
            String dosageForm,
            boolean prescriptionRequired,
            Long pharmacyId,
            String pharmacyName,
            String address,
            String city,
            Integer availableQuantity,
            BigDecimal price
    ) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.genericName = genericName;
        this.brand = brand;
        this.strength = strength;
        this.dosageForm = dosageForm;
        this.prescriptionRequired = prescriptionRequired;
        this.pharmacyId = pharmacyId;
        this.pharmacyName = pharmacyName;
        this.address = address;
        this.city = city;
        this.availableQuantity = availableQuantity;
        this.price = price;
    }

    public Long getMedicineId() { return medicineId; }
    public String getMedicineName() { return medicineName; }
    public String getGenericName() { return genericName; }
    public String getBrand() { return brand; }
    public String getStrength() { return strength; }
    public String getDosageForm() { return dosageForm; }
    public boolean isPrescriptionRequired() { return prescriptionRequired; }
    public Long getPharmacyId() { return pharmacyId; }
    public String getPharmacyName() { return pharmacyName; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public Integer getAvailableQuantity() { return availableQuantity; }
    public BigDecimal getPrice() { return price; }
}