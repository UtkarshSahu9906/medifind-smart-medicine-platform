package com.medifind.pharmacy;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PharmacyRepository extends JpaRepository<Pharmacy, Long> {

    List<Pharmacy> findByStatus(PharmacyStatus status);

    List<Pharmacy> findByOwnerId(Long ownerId);

    boolean existsByPharmacyNameAndOwnerId(String pharmacyName, Long ownerId);
}
