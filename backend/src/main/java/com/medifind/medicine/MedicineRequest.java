package com.medifind.medicine;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedicineRequest {

    @NotBlank(message = "Medicine name is required")
    @Size(max = 150, message = "Medicine name cannot exceed 150 characters")
    private String name;

    @Size(max = 150)
    private String genericName;

    @Size(max = 100)
    private String brand;

    @Size(max = 100)
    private String manufacturer;

    @Size(max = 100)
    private String category;

    @Size(max = 100)
    private String strength;

    @Size(max = 100)
    private String dosageForm;

    private boolean prescriptionRequired;
}