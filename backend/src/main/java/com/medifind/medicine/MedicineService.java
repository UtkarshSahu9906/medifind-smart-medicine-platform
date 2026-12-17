package com.medifind.medicine;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @Transactional
    public MedicineResponse addMedicine(MedicineRequest request) {

        boolean medicineExists =
                medicineRepository
                        .existsByNameIgnoreCaseAndStrengthIgnoreCaseAndDosageFormIgnoreCase(
                                request.getName(),
                                request.getStrength() == null ? "" : request.getStrength(),
                                request.getDosageForm() == null ? "" : request.getDosageForm()
                        );

        if (medicineExists) {
            throw new IllegalArgumentException(
                    "Medicine with the same name, strength and dosage form already exists"
            );
        }

        Medicine medicine = new Medicine();

        medicine.setName(request.getName().trim());
        medicine.setGenericName(request.getGenericName());
        medicine.setBrand(request.getBrand());
        medicine.setManufacturer(request.getManufacturer());
        medicine.setCategory(request.getCategory());
        medicine.setStrength(request.getStrength());
        medicine.setDosageForm(request.getDosageForm());
        medicine.setPrescriptionRequired(request.isPrescriptionRequired());
        medicine.setActive(true);

        Medicine savedMedicine = medicineRepository.save(medicine);

        return mapToResponse(savedMedicine);
    }

    @Transactional
    public MedicineResponse updateMedicine(Long medicineId, MedicineRequest request) {

        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Medicine not found with ID: " + medicineId
                ));

        boolean medicineExists =
                medicineRepository
                        .existsByNameIgnoreCaseAndStrengthIgnoreCaseAndDosageFormIgnoreCaseAndIdNot(
                                request.getName(),
                                request.getStrength() == null ? "" : request.getStrength(),
                                request.getDosageForm() == null ? "" : request.getDosageForm(),
                                medicineId
                        );

        if (medicineExists) {
            throw new IllegalArgumentException(
                    "Another medicine with the same name, strength and dosage form already exists"
            );
        }

        medicine.setName(request.getName().trim());
        medicine.setGenericName(request.getGenericName());
        medicine.setBrand(request.getBrand());
        medicine.setManufacturer(request.getManufacturer());
        medicine.setCategory(request.getCategory());
        medicine.setStrength(request.getStrength());
        medicine.setDosageForm(request.getDosageForm());
        medicine.setPrescriptionRequired(request.isPrescriptionRequired());

        Medicine updatedMedicine = medicineRepository.save(medicine);

        return mapToResponse(updatedMedicine);
    }

    @Transactional(readOnly = true)
    public List<MedicineResponse> getAllMedicines() {

        return medicineRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private MedicineResponse mapToResponse(Medicine medicine) {

        return new MedicineResponse(
                medicine.getId(),
                medicine.getName(),
                medicine.getGenericName(),
                medicine.getBrand(),
                medicine.getManufacturer(),
                medicine.getCategory(),
                medicine.getStrength(),
                medicine.getDosageForm(),
                medicine.isPrescriptionRequired(),
                medicine.isActive(),
                medicine.getCreatedAt()
        );
    }
    @Transactional
    public MedicineResponse updateMedicineStatus(Long medicineId, boolean active) {

        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Medicine not found with ID: " + medicineId
                ));

        medicine.setActive(active);

        Medicine updatedMedicine = medicineRepository.save(medicine);

        return mapToResponse(updatedMedicine);
    }
}