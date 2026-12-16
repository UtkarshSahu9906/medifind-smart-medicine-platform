package com.medifind.pricing;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pricing_config")
public class PricingConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseDeliveryFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerKilometer;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerMinute;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal additionalPickupFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal additionalAgentFee;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public PricingConfig() {
    }

    @PrePersist
    @PreUpdate
    protected void updateTimestamp() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getBaseDeliveryFee() {
        return baseDeliveryFee;
    }

    public void setBaseDeliveryFee(BigDecimal baseDeliveryFee) {
        this.baseDeliveryFee = baseDeliveryFee;
    }

    public BigDecimal getPricePerKilometer() {
        return pricePerKilometer;
    }

    public void setPricePerKilometer(BigDecimal pricePerKilometer) {
        this.pricePerKilometer = pricePerKilometer;
    }

    public BigDecimal getPricePerMinute() {
        return pricePerMinute;
    }

    public void setPricePerMinute(BigDecimal pricePerMinute) {
        this.pricePerMinute = pricePerMinute;
    }

    public BigDecimal getAdditionalPickupFee() {
        return additionalPickupFee;
    }

    public void setAdditionalPickupFee(BigDecimal additionalPickupFee) {
        this.additionalPickupFee = additionalPickupFee;
    }

    public BigDecimal getAdditionalAgentFee() {
        return additionalAgentFee;
    }

    public void setAdditionalAgentFee(BigDecimal additionalAgentFee) {
        this.additionalAgentFee = additionalAgentFee;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}