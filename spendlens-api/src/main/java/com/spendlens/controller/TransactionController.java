package com.spendlens.controller;

import com.spendlens.domain.Category;
import com.spendlens.domain.Transaction;
import com.spendlens.domain.UserRule;
import com.spendlens.dto.request.BulkCategorizeRequest;
import com.spendlens.dto.request.CategoryOverrideRequest;
import com.spendlens.dto.response.ApiResponse;
import com.spendlens.dto.response.TransactionResponse;
import com.spendlens.exception.AccessDeniedException;
import com.spendlens.exception.ResourceNotFoundException;
import com.spendlens.repository.CategoryRepository;
import com.spendlens.repository.TransactionRepository;
import com.spendlens.repository.UserRuleRepository;
import com.spendlens.util.EncryptionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRuleRepository userRuleRepository;
    private final EncryptionUtils encryption;

    public TransactionController(TransactionRepository transactionRepository,
                                  CategoryRepository categoryRepository,
                                  UserRuleRepository userRuleRepository,
                                  EncryptionUtils encryption) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRuleRepository = userRuleRepository;
        this.encryption = encryption;
    }

    @Transactional(readOnly = true)
    @GetMapping
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Authentication auth) {

        UUID userId = UUID.fromString(auth.getName());
        LocalDate startDate = from != null ? from : LocalDate.now().minusYears(1);
        LocalDate endDate = to != null ? to : LocalDate.now();
        int cappedSize = Math.min(size, 200);

        Page<Transaction> txPage = transactionRepository.findByUserIdAndTxDateBetween(
                userId, startDate, endDate,
                PageRequest.of(page, cappedSize, Sort.by(Sort.Direction.DESC, "txDate")));

        Page<TransactionResponse> result = txPage.map(tx -> toResponse(tx));
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Transactional
    @PatchMapping("/{id}/category")
    public ResponseEntity<ApiResponse<TransactionResponse>> overrideCategory(
            @PathVariable UUID id,
            @RequestBody CategoryOverrideRequest req,
            Authentication auth) {

        UUID userId = UUID.fromString(auth.getName());
        Transaction tx = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        if (!tx.getUser().getId().equals(userId)) throw new AccessDeniedException("Access denied");

        Category cat = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        tx.setCategory(cat);
        tx.setManualOverride(true);
        transactionRepository.save(tx);

        // Persist a user rule so future imports for this merchant are categorized correctly
        if (tx.getMerchantNormalized() != null) {
            UserRule rule = userRuleRepository
                    .findByUserIdAndMerchantPattern(userId, tx.getMerchantNormalized())
                    .orElse(new UserRule());
            rule.setUser(tx.getUser());
            rule.setMerchantPattern(tx.getMerchantNormalized());
            rule.setCategory(cat);
            userRuleRepository.save(rule);
        }

        return ResponseEntity.ok(ApiResponse.ok(toResponse(tx)));
    }

    @Transactional
    @PostMapping("/bulk-categorize")
    public ResponseEntity<ApiResponse<Void>> bulkCategorize(
            @RequestBody BulkCategorizeRequest req,
            Authentication auth) {

        UUID userId = UUID.fromString(auth.getName());
        Category cat = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        List<Transaction> toSave = new java.util.ArrayList<>();
        for (UUID txId : req.transactionIds()) {
            transactionRepository.findById(txId).ifPresent(tx -> {
                if (!tx.getUser().getId().equals(userId)) return;
                tx.setCategory(cat);
                tx.setManualOverride(true);
                toSave.add(tx);
            });
        }
        transactionRepository.saveAll(toSave);

        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    private TransactionResponse toResponse(Transaction tx) {
        String description;
        try {
            description = encryption.decrypt(tx.getDescriptionEncrypted());
        } catch (Exception e) {
            description = "";
        }
        return new TransactionResponse(
                tx.getId(),
                tx.getTxDate(),
                tx.getAmount(),
                tx.getTxType(),
                description,
                tx.getMerchantNormalized(),
                tx.getCategory() != null ? tx.getCategory().getId() : null,
                tx.getCategory() != null ? tx.getCategory().getName() : null,
                tx.isManualOverride(),
                tx.getCreatedAt());
    }
}
