package com.medifind.pricing;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class DeliveryPricingService {

    private final PricingConfigRepository pricingRepository;

    public DeliveryPricingService(PricingConfigRepository pricingRepository) {
        this.pricingRepository = pricingRepository;
    }

    @Transactional(readOnly = true)
    public DeliveryPriceResponse calculatePrice(DeliveryPriceRequest request) {

        PricingConfig config = pricingRepository.findByActiveTrue()
                .orElseThrow(() ->
                        new IllegalStateException("Active pricing configuration not found"));

        BigDecimal baseFee = config.getBaseDeliveryFee();

        BigDecimal distanceCharge = config.getPricePerKilometer()
                .multiply(BigDecimal.valueOf(request.getDistanceKm()))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal timeCharge = config.getPricePerMinute()
                .multiply(BigDecimal.valueOf(request.getDurationMinutes()))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal additionalPickupCharge = config.getAdditionalPickupFee()
                .multiply(BigDecimal.valueOf(Math.max(0, request.getPickupCount() - 1)));

        BigDecimal additionalAgentCharge = config.getAdditionalAgentFee()
                .multiply(BigDecimal.valueOf(Math.max(0, request.getAgentCount() - 1)));

        BigDecimal total = baseFee
                .add(distanceCharge)
                .add(timeCharge)
                .add(additionalPickupCharge)
                .add(additionalAgentCharge)
                .setScale(2, RoundingMode.HALF_UP);

        return new DeliveryPriceResponse(
                baseFee,
                distanceCharge,
                timeCharge,
                additionalPickupCharge,
                additionalAgentCharge,
                total
        );
    }
}

