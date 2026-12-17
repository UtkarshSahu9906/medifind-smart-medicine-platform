package com.medifind.pharmacy;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pharmacies")
@RequiredArgsConstructor
public class PharmacyController {

    private final PharmacyService pharmacyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PharmacyResponse registerPharmacy(
            @Valid @RequestBody PharmacyRegistrationRequest request
    ) {
        return pharmacyService.registerPharmacy(request);
    }
}
