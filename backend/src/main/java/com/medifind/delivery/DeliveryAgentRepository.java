package com.medifind.delivery;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeliveryAgentRepository
        extends JpaRepository<DeliveryAgent, Long> {

    List<DeliveryAgent> findByStatus(DeliveryStatus status);

    List<DeliveryAgent> findByStatusAndCurrentLoadLessThan(
            DeliveryStatus status,
            Integer maxCapacity
    );
}