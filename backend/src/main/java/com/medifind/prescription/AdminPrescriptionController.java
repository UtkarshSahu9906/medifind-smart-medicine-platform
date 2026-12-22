package com.medifind.prescription;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/admin/prescriptions")
public class AdminPrescriptionController {

    private final PrescriptionService prescriptionService;

    public AdminPrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @GetMapping("/pending")
    public List<PrescriptionResponse> getPendingPrescriptions() {
        return prescriptionService.getPendingPrescriptions();
    }

    @PatchMapping("/{prescriptionId}/review")
    public PrescriptionResponse review(
            @PathVariable Long prescriptionId,
            @Valid @RequestBody PrescriptionReviewRequest request
    ) {
        return prescriptionService.review(prescriptionId, request);
    }
    @GetMapping("/{prescriptionId}/file")
    public ResponseEntity<Resource> getPrescriptionFile(
            @PathVariable Long prescriptionId
    ) {
        Resource resource =
                prescriptionService.getPrescriptionFile(prescriptionId);

        String filename = resource.getFilename();

        MediaType contentType = MediaType.APPLICATION_OCTET_STREAM;

        if (filename != null && filename.endsWith(".pdf")) {
            contentType = MediaType.APPLICATION_PDF;
        } else if (filename != null &&
                (filename.endsWith(".jpg") || filename.endsWith(".jpeg"))) {
            contentType = MediaType.IMAGE_JPEG;
        } else if (filename != null && filename.endsWith(".png")) {
            contentType = MediaType.IMAGE_PNG;
        }

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + filename + "\""
                )
                .body(resource);
    }
}
