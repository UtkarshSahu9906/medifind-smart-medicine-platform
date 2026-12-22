package com.medifind.prescription;

import com.medifind.medicine.Medicine;
import com.medifind.medicine.MedicineRepository;
import com.medifind.user.Role;
import com.medifind.user.User;
import com.medifind.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
@Service
public class PrescriptionService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final PrescriptionRepository prescriptionRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    private final Path storageDirectory = Path.of(
            System.getProperty("user.home"),
            ".medifind",
            "prescriptions"
    );

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            MedicineRepository medicineRepository,
            UserRepository userRepository
    ) {
        this.prescriptionRepository = prescriptionRepository;
        this.medicineRepository = medicineRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException("User is not authenticated");
        }

        return userRepository.findByEmail(authentication.getName())
                .filter(User::isActive)
                .orElseThrow(() ->
                        new IllegalArgumentException("Active user not found"));
    }

    @Transactional
    public PrescriptionResponse upload(Long medicineId, MultipartFile file) {

        User customer = getCurrentUser();

        if (customer.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException("Only customers can upload prescriptions");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Prescription file is required");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Maximum file size is 5 MB");
        }

        Medicine medicine = medicineRepository.findByIdAndActiveTrue(medicineId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Active medicine not found"));

        if (!medicine.isPrescriptionRequired()) {
            throw new IllegalArgumentException(
                    "This medicine does not require a prescription"
            );
        }

        try {
            byte[] content = file.getBytes();
            String extension = detectFileType(content);

            Files.createDirectories(storageDirectory);

            String storedFileName = UUID.randomUUID() + extension;
            Path destination = storageDirectory.resolve(storedFileName);

            Files.write(
                    destination,
                    content,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE
            );

            Prescription prescription = new Prescription();
            prescription.setCustomer(customer);
            prescription.setMedicine(medicine);
            prescription.setStoredFileName(storedFileName);
            prescription.setStatus(PrescriptionStatus.PENDING);

            return new PrescriptionResponse(
                    prescriptionRepository.save(prescription)
            );

        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Unable to store prescription file"
            );
        }
    }

    private String detectFileType(byte[] content) {

        if (content.length >= 5
                && content[0] == '%'
                && content[1] == 'P'
                && content[2] == 'D'
                && content[3] == 'F'
                && content[4] == '-') {
            return ".pdf";
        }

        if (content.length >= 3
                && (content[0] & 0xFF) == 0xFF
                && (content[1] & 0xFF) == 0xD8
                && (content[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }

        if (content.length >= 8
                && (content[0] & 0xFF) == 0x89
                && content[1] == 'P'
                && content[2] == 'N'
                && content[3] == 'G'
                && (content[4] & 0xFF) == 0x0D
                && (content[5] & 0xFF) == 0x0A
                && (content[6] & 0xFF) == 0x1A
                && (content[7] & 0xFF) == 0x0A) {
            return ".png";
        }

        throw new IllegalArgumentException(
                "Only valid PDF, JPG, and PNG files are accepted"
        );
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getMyPrescriptions() {
        User customer = getCurrentUser();

        return prescriptionRepository
                .findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(PrescriptionResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getPendingPrescriptions() {
        return prescriptionRepository
                .findByStatusOrderByCreatedAtAsc(PrescriptionStatus.PENDING)
                .stream()
                .map(PrescriptionResponse::new)
                .toList();
    }

    @Transactional
    public PrescriptionResponse review(
            Long prescriptionId,
            PrescriptionReviewRequest request
    ) {
        if (request.getStatus() != PrescriptionStatus.APPROVED
                && request.getStatus() != PrescriptionStatus.REJECTED) {
            throw new IllegalArgumentException(
                    "Review status must be APPROVED or REJECTED"
            );
        }

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Prescription not found"));

        if (prescription.getStatus() != PrescriptionStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending prescriptions can be reviewed"
            );
        }

        prescription.setStatus(request.getStatus());
        prescription.setAdminRemarks(request.getAdminRemarks());
        prescription.setReviewedAt(LocalDateTime.now());

        return new PrescriptionResponse(
                prescriptionRepository.save(prescription)
        );
    }

    @Transactional(readOnly = true)
    public boolean hasApprovedPrescription(
            Long prescriptionId,
            Long customerId,
            Long medicineId
    ) {
        return prescriptionRepository
                .existsByIdAndCustomerIdAndMedicineIdAndStatus(
                        prescriptionId,
                        customerId,
                        medicineId,
                        PrescriptionStatus.APPROVED
                );
    }
    @Transactional(readOnly = true)
    public Resource getPrescriptionFile(Long prescriptionId) {

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Prescription not found"));

        try {
            Path filePath = storageDirectory
                    .resolve(prescription.getStoredFileName())
                    .normalize();

            if (!filePath.startsWith(storageDirectory.normalize())) {
                throw new IllegalArgumentException("Invalid file path");
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalArgumentException("Prescription file not found");
            }

            return resource;

        } catch (IOException exception) {
            throw new IllegalArgumentException("Unable to read prescription file");
        }
    }
}
