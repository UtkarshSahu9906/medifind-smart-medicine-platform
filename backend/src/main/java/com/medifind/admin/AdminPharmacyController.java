package com.medifind.admin;

import com.medifind.pharmacy.PharmacyResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController
@RequestMapping("/api/admin/pharmacies")
public class AdminPharmacyController {

    private final AdminPharmacyService adminPharmacyService;

    public AdminPharmacyController(
            AdminPharmacyService adminPharmacyService) {
        this.adminPharmacyService = adminPharmacyService;
    }

    @GetMapping("/pending")
    public List<PharmacyResponse> getPendingPharmacies() {
        return adminPharmacyService.getPendingPharmacies();
    }
    @PatchMapping("/{pharmacyId}/verify")
    public PharmacyResponse verifyPharmacy(
            @PathVariable Long pharmacyId) {

        return adminPharmacyService.verifyPharmacy(pharmacyId);
    }
    @PatchMapping("/{pharmacyId}/reject")
    public PharmacyResponse rejectPharmacy(
            @PathVariable Long pharmacyId) {
        return adminPharmacyService.rejectPharmacy(pharmacyId);
    }
}