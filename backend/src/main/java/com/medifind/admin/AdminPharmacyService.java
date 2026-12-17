package com.medifind.admin;

import com.medifind.pharmacy.Pharmacy;
import com.medifind.pharmacy.PharmacyRepository;
import com.medifind.pharmacy.PharmacyResponse;
import com.medifind.pharmacy.PharmacyStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminPharmacyService {

    private final PharmacyRepository pharmacyRepository;

    public AdminPharmacyService(PharmacyRepository pharmacyRepository) {
        this.pharmacyRepository = pharmacyRepository;
    }

    @Transactional(readOnly = true)
    public List<PharmacyResponse> getPendingPharmacies() {

        List<Pharmacy> pharmacies =
                pharmacyRepository.findByStatus(PharmacyStatus.PENDING);

        return pharmacies.stream()
                .map(pharmacy -> new PharmacyResponse(
                        pharmacy.getId(),
                        pharmacy.getPharmacyName(),
                        pharmacy.getAddress(),
                        pharmacy.getCity(),
                        pharmacy.getState(),
                        pharmacy.getPostalCode(),
                        pharmacy.getLatitude(),
                        pharmacy.getLongitude(),
                        pharmacy.getPhone(),
                        pharmacy.getOwner().getId(),
                        pharmacy.getStatus(),
                        pharmacy.getCreatedAt()
                ))
                .toList();
    }

    @Transactional
    public PharmacyResponse verifyPharmacy(Long pharmacyId) {

        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Pharmacy not found"));

        if (pharmacy.getStatus() != PharmacyStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending pharmacies can be verified");
        }

        pharmacy.setStatus(PharmacyStatus.VERIFIED);

        Pharmacy savedPharmacy = pharmacyRepository.save(pharmacy);

        return new PharmacyResponse(
                savedPharmacy.getId(),
                savedPharmacy.getPharmacyName(),
                savedPharmacy.getAddress(),
                savedPharmacy.getCity(),
                savedPharmacy.getState(),
                savedPharmacy.getPostalCode(),
                savedPharmacy.getLatitude(),
                savedPharmacy.getLongitude(),
                savedPharmacy.getPhone(),
                savedPharmacy.getOwner().getId(),
                savedPharmacy.getStatus(),
                savedPharmacy.getCreatedAt()
        );
    }
    @Transactional
    public PharmacyResponse rejectPharmacy(Long pharmacyId) {

        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Pharmacy not found"));

        if (pharmacy.getStatus() != PharmacyStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending pharmacies can be rejected");
        }

        pharmacy.setStatus(PharmacyStatus.REJECTED);

        Pharmacy savedPharmacy = pharmacyRepository.save(pharmacy);

        return new PharmacyResponse(
                savedPharmacy.getId(),
                savedPharmacy.getPharmacyName(),
                savedPharmacy.getAddress(),
                savedPharmacy.getCity(),
                savedPharmacy.getState(),
                savedPharmacy.getPostalCode(),
                savedPharmacy.getLatitude(),
                savedPharmacy.getLongitude(),
                savedPharmacy.getPhone(),
                savedPharmacy.getOwner().getId(),
                savedPharmacy.getStatus(),
                savedPharmacy.getCreatedAt()
        );
    }
}