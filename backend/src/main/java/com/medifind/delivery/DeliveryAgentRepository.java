
package com.medifind.delivery;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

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
}
