package com.medifind.inventory;

import com.medifind.medicine.Medicine;
import com.medifind.medicine.MedicineRepository;
import com.medifind.pharmacy.Pharmacy;
import com.medifind.pharmacy.PharmacyRepository;
import com.medifind.pharmacy.PharmacyStatus;
import com.medifind.user.User;
import com.medifind.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.medifind.user.Role;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final PharmacyRepository pharmacyRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    @CacheEvict(
            cacheNames = {"medicineSearch", "myInventory"},
            allEntries = true
    )    @Transactional
    public InventoryResponse addInventory(InventoryRequest request) {

        User owner = getAuthenticatedOwner();

        Pharmacy pharmacy = pharmacyRepository
                .findById(request.getPharmacyId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Pharmacy not found"));

        if (!pharmacy.getOwner().getId().equals(owner.getId())) {
            throw new IllegalArgumentException(
                    "You cannot manage another owner's pharmacy inventory"
            );
        }

        if (pharmacy.getStatus() != PharmacyStatus.VERIFIED) {
            throw new IllegalArgumentException(
                    "Only verified pharmacies can manage inventory"
            );
        }

        Medicine medicine = medicineRepository
                .findByIdAndActiveTrue(request.getMedicineId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Active medicine not found"
                        ));

        if (inventoryRepository.existsByPharmacyIdAndMedicineId(
                pharmacy.getId(),
                medicine.getId()
        )) {
            throw new IllegalArgumentException(
                    "This medicine already exists in pharmacy inventory"
            );
        }

        Inventory inventory = new Inventory();

        inventory.setPharmacy(pharmacy);
        inventory.setMedicine(medicine);
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        inventory.setPrice(request.getPrice());
        inventory.setActive(true);

        Inventory savedInventory = inventoryRepository.save(inventory);

        return mapToResponse(savedInventory);
    }

    private User getAuthenticatedOwner() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User owner = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (owner.getRole() != Role.PHARMACY_OWNER) {
            throw new IllegalArgumentException(
                    "Only pharmacy owners can manage inventory");
        }

        if (!owner.isActive()) {
            throw new IllegalArgumentException("Account is inactive");
        }

        return owner;
    }

    private InventoryResponse mapToResponse(Inventory inventory) {

        return new InventoryResponse(
                inventory.getId(),
                inventory.getPharmacy().getId(),
                inventory.getPharmacy().getPharmacyName(),
                inventory.getMedicine().getId(),
                inventory.getMedicine().getName(),
                inventory.getMedicine().getGenericName(),
                inventory.getMedicine().getStrength(),
                inventory.getMedicine().getDosageForm(),
                inventory.getAvailableQuantity(),
                inventory.getPrice(),
                inventory.isActive(),
                inventory.getUpdatedAt()
        );
    }
    @Cacheable(
            value = "myInventory",
            key = "T(org.springframework.security.core.context.SecurityContextHolder).getContext().getAuthentication().getName()"
    )
    @Transactional(readOnly = true)
    public java.util.List<InventoryResponse> getMyInventory() {

        User owner = getAuthenticatedOwner();

        return inventoryRepository.findByPharmacyOwnerId(owner.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @CacheEvict(
            cacheNames = {"medicineSearch", "myInventory"},
            allEntries = true
    )    @Transactional
    public InventoryResponse updateInventory(
            Long inventoryId,
            InventoryRequest request
    ) {

        User owner = getAuthenticatedOwner();

        Inventory inventory = inventoryRepository
                .findByIdAndPharmacyOwnerId(inventoryId, owner.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Inventory not found or access denied"
                        ));

        if (inventory.getPharmacy().getStatus() != PharmacyStatus.VERIFIED) {
            throw new IllegalArgumentException(
                    "Only verified pharmacies can manage inventory"
            );
        }

        Medicine medicine = medicineRepository
                .findByIdAndActiveTrue(request.getMedicineId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Active medicine not found"
                        ));

        if (!inventory.getMedicine().getId().equals(medicine.getId())) {
            throw new IllegalArgumentException(
                    "Medicine cannot be changed during inventory update"
            );
        }

        if (!inventory.getPharmacy().getId().equals(request.getPharmacyId())) {
            throw new IllegalArgumentException(
                    "Pharmacy cannot be changed during inventory update"
            );
        }

        inventory.setAvailableQuantity(request.getAvailableQuantity());
        inventory.setPrice(request.getPrice());

        Inventory updatedInventory = inventoryRepository.save(inventory);

        return mapToResponse(updatedInventory);
    }
    @CacheEvict(
            cacheNames = {"medicineSearch", "myInventory"},
            allEntries = true
    )    @Transactional
    public InventoryResponse updateInventoryStatus(
            Long inventoryId,
            boolean active
    ) {

        User owner = getAuthenticatedOwner();

        Inventory inventory = inventoryRepository
                .findByIdAndPharmacyOwnerId(inventoryId, owner.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Inventory not found or access denied"
                        ));

        if (inventory.getPharmacy().getStatus() != PharmacyStatus.VERIFIED) {
            throw new IllegalArgumentException(
                    "Only verified pharmacies can manage inventory"
            );
        }

        inventory.setActive(active);

        Inventory updatedInventory = inventoryRepository.save(inventory);

        return mapToResponse(updatedInventory);
    }
}