package com.medifind.search;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
public class MedicineSearchController {

    private final MedicineSearchService medicineSearchService;

    @GetMapping("/search")
    public List<MedicineSearchResponse> searchMedicines(
            @RequestParam String keyword
    ) {
        return medicineSearchService.searchMedicines(keyword);
    }
}