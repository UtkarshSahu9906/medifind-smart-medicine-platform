package com.medifind.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByPharmacyId(Long pharmacyId);

    List<Inventory> findByMedicineId(Long medicineId);

    List<Inventory> findByMedicineIdAndActiveTrue(Long medicineId);

    Optional<Inventory> findByPharmacyIdAndMedicineId(
            Long pharmacyId,
            Long medicineId
    );

    boolean existsByPharmacyIdAndMedicineId(
            Long pharmacyId,
            Long medicineId
    );

    List<Inventory> findByPharmacyOwnerId(Long ownerId);

    Optional<Inventory> findByIdAndPharmacyOwnerId(
            Long inventoryId,
            Long ownerId
    );
}