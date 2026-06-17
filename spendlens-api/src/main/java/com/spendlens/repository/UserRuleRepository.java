package com.spendlens.repository;

import com.spendlens.domain.UserRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRuleRepository extends JpaRepository<UserRule, UUID> {
    List<UserRule> findByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<UserRule> findByUserIdAndMerchantPattern(UUID userId, String merchantPattern);
}
