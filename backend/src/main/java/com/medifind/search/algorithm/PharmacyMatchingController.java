package com.medifind.search.algorithm;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
public class PharmacyMatchingController {

    private final PharmacyMatchingService pharmacyMatchingService;

    @PostMapping("/match")
    public ResponseEntity<PharmacyMatchResponse> findBestPharmacyCombination(
            @Valid @RequestBody PharmacyMatchRequest request
    ) {

        PharmacyMatchResponse response =
                pharmacyMatchingService.findBestPharmacyCombination(request);

        return ResponseEntity.ok(response);
    }
}