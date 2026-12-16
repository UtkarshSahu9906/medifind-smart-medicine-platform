package com.medifind.order;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderPharmacyRepository
        extends JpaRepository<OrderPharmacy, Long> {

    List<OrderPharmacy> findByOrderId(Long orderId);

    List<OrderPharmacy> findByPharmacyId(Long pharmacyId);

    boolean existsByOrderIdAndPharmacyId(
            Long orderId,
            Long pharmacyId
    );
}