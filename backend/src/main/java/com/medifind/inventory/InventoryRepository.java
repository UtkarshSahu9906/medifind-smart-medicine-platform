package com.medifind.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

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
    @Query("""
    SELECT i FROM Inventory i
    JOIN i.medicine m
    JOIN i.pharmacy p
    WHERE (
        LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(m.genericName) LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
    AND m.active = true
    AND i.active = true
    AND i.availableQuantity > 0
    AND p.status = com.medifind.pharmacy.PharmacyStatus.VERIFIED
    ORDER BY m.name ASC, i.price ASC
""")
    List<Inventory> searchAvailableMedicines(
            @Param("keyword") String keyword
    );

    @Query("""
    SELECT i FROM Inventory i
    JOIN FETCH i.medicine m
    JOIN FETCH i.pharmacy p
    WHERE m.active = true
    AND i.active = true
    AND i.availableQuantity > 0
    AND p.status = com.medifind.pharmacy.PharmacyStatus.VERIFIED
    ORDER BY p.id ASC
""")
    List<Inventory> findAllEligibleInventory();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT i FROM Inventory i
    JOIN FETCH i.medicine m
    JOIN FETCH i.pharmacy p
    WHERE i.id IN :inventoryIds
    ORDER BY i.id ASC
""")
    List<Inventory> findAllByIdInForUpdate(
            @Param("inventoryIds") List<Long> inventoryIds
    );
}