package com.spendlens.controller;

import com.spendlens.domain.Subscription;
import com.spendlens.dto.response.ApiResponse;
import com.spendlens.dto.response.SubscriptionResponse;
import com.spendlens.exception.AccessDeniedException;
import com.spendlens.exception.ResourceNotFoundException;
import com.spendlens.repository.SubscriptionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/subscriptions")
public class SubscriptionController {

    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionController(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> list(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        List<SubscriptionResponse> subs = subscriptionRepository
                .findByUserIdAndIsDismissedFalseOrderByDetectedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(subs));
    }

    @Transactional
    @PostMapping("/{id}/dismiss")
    public ResponseEntity<ApiResponse<Void>> dismiss(
            @PathVariable UUID id, Authentication auth) {

        UUID userId = UUID.fromString(auth.getName());
        Subscription sub = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        if (!sub.getUser().getId().equals(userId)) throw new AccessDeniedException("Access denied");

        sub.setDismissed(true);
        subscriptionRepository.save(sub);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @Transactional
    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> newAlerts(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        List<SubscriptionResponse> alerts = subscriptionRepository.findByUserId(userId)
                .stream()
                .filter(s -> !s.isNewAlertShown() && !s.isDismissed())
                .map(s -> {
                    s.setNewAlertShown(true);
                    subscriptionRepository.save(s);
                    return toResponse(s);
                })
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(alerts));
    }

    private SubscriptionResponse toResponse(Subscription s) {
        return new SubscriptionResponse(s.getId(), s.getMerchantNormalized(),
                s.getAmount(), s.getLastChargeDate(), s.getNextEstimatedDate(), s.isDismissed());
    }
}
