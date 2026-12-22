package com.medifind.delivery;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface DeliveryAgentRepository
        extends JpaRepository<DeliveryAgent, Long> {

    List<DeliveryAgent> findByStatus(DeliveryStatus status);

    @Query("""
        SELECT agent
        FROM DeliveryAgent agent
        WHERE agent.status = :status
        AND agent.currentLoad < agent.maxCapacity
    """)
    List<DeliveryAgent> findAvailableAgentsWithCapacity(
            @Param("status") DeliveryStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT agent
        FROM DeliveryAgent agent
        WHERE agent.id = :agentId
    """)
    Optional<DeliveryAgent> findByIdForUpdate(
            @Param("agentId") Long agentId
    );
}