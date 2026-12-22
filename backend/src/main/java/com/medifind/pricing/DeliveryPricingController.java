package com.medifind.pricing;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/delivery-pricing")
public class DeliveryPricingController {

    private final DeliveryPricingService pricingService;

    public DeliveryPricingController(DeliveryPricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<DeliveryPriceResponse> calculatePrice(
            @Valid @RequestBody DeliveryPriceRequest request
    ) {
        return ResponseEntity.ok(pricingService.calculatePrice(request));
    }
}
