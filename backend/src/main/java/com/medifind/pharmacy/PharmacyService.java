package com.medifind.pharmacy;

import com.medifind.user.Role;
import com.medifind.user.User;
import com.medifind.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PharmacyService {

    private final PharmacyRepository pharmacyRepository;
    private final UserRepository userRepository;

    @Transactional
    public PharmacyResponse registerPharmacy(
            PharmacyRegistrationRequest request
    ) {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User owner = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (owner.getRole() != Role.PHARMACY_OWNER) {
            throw new IllegalArgumentException(
                    "Only pharmacy owners can register pharmacies"
            );
        }

        if (!owner.isActive()) {
            throw new IllegalArgumentException("Account is inactive");
        }

        if (pharmacyRepository.existsByPharmacyNameAndOwnerId(
                request.getPharmacyName(),
                owner.getId()
        )) {
            throw new IllegalArgumentException(
                    "You have already registered this pharmacy"
            );
        }

        Pharmacy pharmacy = new Pharmacy();

        pharmacy.setPharmacyName(request.getPharmacyName());
        pharmacy.setAddress(request.getAddress());
        pharmacy.setCity(request.getCity());
        pharmacy.setState(request.getState());
        pharmacy.setPostalCode(request.getPostalCode());
        pharmacy.setLatitude(request.getLatitude());
        pharmacy.setLongitude(request.getLongitude());
        pharmacy.setPhone(request.getPhone());
        pharmacy.setOwner(owner);
        pharmacy.setStatus(PharmacyStatus.PENDING);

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
                owner.getId(),
                savedPharmacy.getStatus(),
                savedPharmacy.getCreatedAt()
        );
    }
}
