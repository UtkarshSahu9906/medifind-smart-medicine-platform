package com.medifind.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderPharmacyRepository
        extends JpaRepository<OrderPharmacy, Long> {

    List<OrderPharmacy> findByOrderId(Long orderId);

    List<OrderPharmacy> findByPharmacyId(Long pharmacyId);

    boolean existsByOrderIdAndPharmacyId(
            Long orderId,
            Long pharmacyId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT op
        FROM OrderPharmacy op
        JOIN FETCH op.order
        JOIN FETCH op.pharmacy
        WHERE op.id = :orderPharmacyId
    """)
    Optional<OrderPharmacy> findByIdForUpdate(
            @Param("orderPharmacyId") Long orderPharmacyId
    );
}