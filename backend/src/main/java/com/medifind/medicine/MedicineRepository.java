package com.medifind.medicine;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    List<Medicine> findByGenericNameContainingIgnoreCaseAndActiveTrue(String genericName);

    boolean existsByNameIgnoreCaseAndStrengthIgnoreCaseAndDosageFormIgnoreCase(
            String name,
            String strength,
            String dosageForm
    );

    List<Medicine> findAllByOrderByNameAsc();
    boolean existsByNameIgnoreCaseAndStrengthIgnoreCaseAndDosageFormIgnoreCaseAndIdNot(
            String name,
            String strength,
            String dosageForm,
            Long id
    );
}