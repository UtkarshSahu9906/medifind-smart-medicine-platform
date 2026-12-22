package com.medifind.prescription;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping(
            value = "/{medicineId}/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public PrescriptionResponse upload(
            @PathVariable Long medicineId,
            @RequestParam("file") MultipartFile file
    ) {
        return prescriptionService.upload(medicineId, file);
    }

    @GetMapping("/my")
    public List<PrescriptionResponse> getMyPrescriptions() {
        return prescriptionService.getMyPrescriptions();
    }
}
