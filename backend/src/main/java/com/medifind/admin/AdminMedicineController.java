package com.medifind.admin;

import com.medifind.medicine.MedicineRequest;
import com.medifind.medicine.MedicineResponse;
import com.medifind.medicine.MedicineService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/medicines")
public class AdminMedicineController {

    private final MedicineService medicineService;

    public AdminMedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicineResponse addMedicine(
            @Valid @RequestBody MedicineRequest request) {
        return medicineService.addMedicine(request);
    }

    @GetMapping
    public List<MedicineResponse> getAllMedicines() {
        return medicineService.getAllMedicines();
    }
    @PutMapping("/{medicineId}")
    public MedicineResponse updateMedicine(
            @PathVariable Long medicineId,
            @Valid @RequestBody MedicineRequest request
    ) {
        return medicineService.updateMedicine(medicineId, request);
    }

    @PatchMapping("/{medicineId}/activate")
    public MedicineResponse activateMedicine(@PathVariable Long medicineId) {
        return medicineService.updateMedicineStatus(medicineId, true);
    }

    @PatchMapping("/{medicineId}/deactivate")
    public MedicineResponse deactivateMedicine(@PathVariable Long medicineId) {
        return medicineService.updateMedicineStatus(medicineId, false);
    }
}