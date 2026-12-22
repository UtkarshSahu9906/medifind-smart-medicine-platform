package com.medifind.prescription;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PrescriptionReviewRequest {

    @NotNull(message = "Review status is required")
    private PrescriptionStatus status;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String adminRemarks;

    public PrescriptionStatus getStatus() {
        return status;
    }

    public void setStatus(PrescriptionStatus status) {
        this.status = status;
    }

    public String getAdminRemarks() {
        return adminRemarks;
    }

    public void setAdminRemarks(String adminRemarks) {
        this.adminRemarks = adminRemarks;
    }
}
