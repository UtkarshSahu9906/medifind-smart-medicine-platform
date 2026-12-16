package com.medifind.order;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderPharmacyItemRepository
        extends JpaRepository<OrderPharmacyItem, Long> {

    List<OrderPharmacyItem> findByOrderPharmacyId(Long orderPharmacyId);

    List<OrderPharmacyItem> findByOrderItemId(Long orderItemId);
}