package com.medifind.prescription;

import java.time.LocalDateTime;

public class PrescriptionResponse {

    private Long id;
    private Long medicineId;
    private String medicineName;
    private PrescriptionStatus status;
    private String adminRemarks;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    public PrescriptionResponse(Prescription prescription) {
        this.id = prescription.getId();
        this.medicineId = prescription.getMedicine().getId();
        this.medicineName = prescription.getMedicine().getName();
        this.status = prescription.getStatus();
        this.adminRemarks = prescription.getAdminRemarks();
        this.createdAt = prescription.getCreatedAt();
        this.reviewedAt = prescription.getReviewedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public PrescriptionStatus getStatus() {
        return status;
    }

    public String getAdminRemarks() {
        return adminRemarks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }
}
