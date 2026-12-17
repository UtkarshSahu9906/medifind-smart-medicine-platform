package com.medifind.medicine;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class MedicineResponse {

    private Long id;
    private String name;
    private String genericName;
    private String brand;
    private String manufacturer;
    private String category;
    private String strength;
    private String dosageForm;
    private boolean prescriptionRequired;
    private boolean active;
    private LocalDateTime createdAt;
}