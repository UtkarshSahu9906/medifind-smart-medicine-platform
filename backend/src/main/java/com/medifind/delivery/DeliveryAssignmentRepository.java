
package com.medifind.delivery;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeliveryAssignmentRepository
        extends JpaRepository<DeliveryAssignment, Long> {

    List<DeliveryAssignment> findByDeliveryAgentId(Long deliveryAgentId);

    List<DeliveryAssignment> findByOrderPharmacyId(Long orderPharmacyId);

    List<DeliveryAssignment> findByStatus(DeliveryStatus status);

    boolean existsByOrderPharmacyId(Long orderPharmacyId);
}
