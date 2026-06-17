package com.spendlens.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
    name = "transactions",
    indexes = {
        @Index(name = "idx_tx_user_date", columnList = "user_id,tx_date"),
        @Index(name = "idx_tx_user_category", columnList = "user_id,category_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "idx_tx_dedup",
            columnNames = {"user_id", "tx_date", "amount", "merchant_normalized"})
    }
)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "statement_id", nullable = false)
    private Statement statement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "tx_date", nullable = false)
    private LocalDate txDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "tx_type", nullable = false, length = 20)
    private String txType;

    @Column(name = "description_encrypted", nullable = false, columnDefinition = "BYTEA")
    private byte[] descriptionEncrypted;

    @Column(name = "merchant_normalized", length = 255)
    private String merchantNormalized;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "is_manual_override", nullable = false)
    private boolean isManualOverride = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getId() { return id; }

    public Statement getStatement() { return statement; }
    public void setStatement(Statement statement) { this.statement = statement; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDate getTxDate() { return txDate; }
    public void setTxDate(LocalDate txDate) { this.txDate = txDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getTxType() { return txType; }
    public void setTxType(String txType) { this.txType = txType; }

    public byte[] getDescriptionEncrypted() { return descriptionEncrypted; }
    public void setDescriptionEncrypted(byte[] descriptionEncrypted) { this.descriptionEncrypted = descriptionEncrypted; }

    public String getMerchantNormalized() { return merchantNormalized; }
    public void setMerchantNormalized(String merchantNormalized) { this.merchantNormalized = merchantNormalized; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public boolean isManualOverride() { return isManualOverride; }
    public void setManualOverride(boolean manualOverride) { isManualOverride = manualOverride; }

    public Instant getCreatedAt() { return createdAt; }
}
