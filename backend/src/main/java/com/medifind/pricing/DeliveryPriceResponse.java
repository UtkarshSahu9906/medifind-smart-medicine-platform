package com.medifind.pricing;

import java.math.BigDecimal;

public class DeliveryPriceResponse {

    private final BigDecimal baseFee;
    private final BigDecimal distanceCharge;
    private final BigDecimal timeCharge;
    private final BigDecimal additionalPickupCharge;
    private final BigDecimal additionalAgentCharge;
    private final BigDecimal totalDeliveryFee;

    public DeliveryPriceResponse(
            BigDecimal baseFee,
            BigDecimal distanceCharge,
            BigDecimal timeCharge,
            BigDecimal additionalPickupCharge,
            BigDecimal additionalAgentCharge,
            BigDecimal totalDeliveryFee
    ) {
        this.baseFee = baseFee;
        this.distanceCharge = distanceCharge;
        this.timeCharge = timeCharge;
        this.additionalPickupCharge = additionalPickupCharge;
        this.additionalAgentCharge = additionalAgentCharge;
        this.totalDeliveryFee = totalDeliveryFee;
    }

    public BigDecimal getBaseFee() {
        return baseFee;
    }

    public BigDecimal getDistanceCharge() {
        return distanceCharge;
    }

    public BigDecimal getTimeCharge() {
        return timeCharge;
    }

    public BigDecimal getAdditionalPickupCharge() {
        return additionalPickupCharge;
    }

    public BigDecimal getAdditionalAgentCharge() {
        return additionalAgentCharge;
    }

    public BigDecimal getTotalDeliveryFee() {
        return totalDeliveryFee;
    }
}
