package com.medifind.search;

import com.medifind.inventory.Inventory;
import com.medifind.inventory.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineSearchService {

    private final InventoryRepository inventoryRepository;

    @Cacheable(value = "medicineSearch", key = "#keyword.trim().toLowerCase()")
    @Transactional(readOnly = true)
    public List<MedicineSearchResponse> searchMedicines(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty");
        }

        List<Inventory> inventories =
                inventoryRepository.searchAvailableMedicines(
                        keyword.trim()
                );

        return inventories.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private MedicineSearchResponse mapToResponse(Inventory inventory) {

        return new MedicineSearchResponse(
                inventory.getMedicine().getId(),
                inventory.getMedicine().getName(),
                inventory.getMedicine().getGenericName(),
                inventory.getMedicine().getBrand(),
                inventory.getMedicine().getStrength(),
                inventory.getMedicine().getDosageForm(),
                inventory.getMedicine().isPrescriptionRequired(),
                inventory.getPharmacy().getId(),
                inventory.getPharmacy().getPharmacyName(),
                inventory.getPharmacy().getAddress(),
                inventory.getPharmacy().getCity(),
                inventory.getAvailableQuantity(),
                inventory.getPrice()
        );
    }
}