package com.medifind.prescription;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PrescriptionRepository
        extends JpaRepository<Prescription, Long> {

    List<Prescription> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Prescription> findByStatusOrderByCreatedAtAsc(
            PrescriptionStatus status
    );

    Optional<Prescription> findByIdAndCustomerId(Long id, Long customerId);

    Optional<Prescription> findByIdAndCustomerIdAndMedicineIdAndStatus(
            Long id,
            Long customerId,
            Long medicineId,
            PrescriptionStatus status
    );

    boolean existsByIdAndCustomerIdAndMedicineIdAndStatus(
            Long id,
            Long customerId,
            Long medicineId,
            PrescriptionStatus status
    );
}
