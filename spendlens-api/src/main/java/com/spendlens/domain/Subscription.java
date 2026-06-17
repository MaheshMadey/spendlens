package com.spendlens.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
    name = "subscriptions",
    uniqueConstraints = {
        @UniqueConstraint(name = "idx_sub_user_merchant",
            columnNames = {"user_id", "merchant_normalized"})
    }
)
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "merchant_normalized", nullable = false, length = 255)
    private String merchantNormalized;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "last_charge_date", nullable = false)
    private LocalDate lastChargeDate;

    @Column(name = "next_estimated_date")
    private LocalDate nextEstimatedDate;

    @Column(name = "is_dismissed", nullable = false)
    private boolean isDismissed = false;

    @Column(name = "is_new_alert_shown", nullable = false)
    private boolean isNewAlertShown = false;

    @Column(name = "detected_at", nullable = false, updatable = false)
    private Instant detectedAt;

    @PrePersist
    protected void onCreate() {
        detectedAt = Instant.now();
    }

    public UUID getId() { return id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getMerchantNormalized() { return merchantNormalized; }
    public void setMerchantNormalized(String merchantNormalized) { this.merchantNormalized = merchantNormalized; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getLastChargeDate() { return lastChargeDate; }
    public void setLastChargeDate(LocalDate lastChargeDate) { this.lastChargeDate = lastChargeDate; }

    public LocalDate getNextEstimatedDate() { return nextEstimatedDate; }
    public void setNextEstimatedDate(LocalDate nextEstimatedDate) { this.nextEstimatedDate = nextEstimatedDate; }

    public boolean isDismissed() { return isDismissed; }
    public void setDismissed(boolean dismissed) { isDismissed = dismissed; }

    public boolean isNewAlertShown() { return isNewAlertShown; }
    public void setNewAlertShown(boolean newAlertShown) { isNewAlertShown = newAlertShown; }

    public Instant getDetectedAt() { return detectedAt; }
}
