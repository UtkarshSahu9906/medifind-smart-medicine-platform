package com.medifind.delivery;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeliveryAssignmentRepository
        extends JpaRepository<DeliveryAssignment, Long> {

    List<DeliveryAssignment> findByDeliveryAgentId(Long deliveryAgentId);

    List<DeliveryAssignment> findByOrderPharmacyId(Long orderPharmacyId);

    List<DeliveryAssignment> findByStatus(DeliveryStatus status);

    boolean existsByOrderPharmacyId(Long orderPharmacyId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT assignment
        FROM DeliveryAssignment assignment
        WHERE assignment.id = :assignmentId
    """)
    Optional<DeliveryAssignment> findByIdForUpdate(
            @Param("assignmentId") Long assignmentId
    );
}