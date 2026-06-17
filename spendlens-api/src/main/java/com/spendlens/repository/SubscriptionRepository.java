package com.spendlens.repository;

import com.spendlens.domain.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {
    List<Subscription> findByUserIdAndIsDismissedFalseOrderByDetectedAtDesc(UUID userId);
    Optional<Subscription> findByUserIdAndMerchantNormalized(UUID userId, String merchantNormalized);
    List<Subscription> findByUserId(UUID userId);
}
