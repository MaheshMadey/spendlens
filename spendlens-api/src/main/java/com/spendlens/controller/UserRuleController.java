package com.spendlens.controller;

import com.spendlens.domain.Category;
import com.spendlens.domain.User;
import com.spendlens.domain.UserRule;
import com.spendlens.dto.request.CreateUserRuleRequest;
import com.spendlens.dto.response.ApiResponse;
import com.spendlens.dto.response.UserRuleResponse;
import com.spendlens.exception.AccessDeniedException;
import com.spendlens.exception.ResourceNotFoundException;
import com.spendlens.repository.CategoryRepository;
import com.spendlens.repository.UserRepository;
import com.spendlens.repository.UserRuleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rules")
public class UserRuleController {

    private final UserRuleRepository userRuleRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public UserRuleController(UserRuleRepository userRuleRepository,
                               CategoryRepository categoryRepository,
                               UserRepository userRepository) {
        this.userRuleRepository = userRuleRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserRuleResponse>>> list(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        List<UserRuleResponse> rules = userRuleRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(r -> new UserRuleResponse(r.getId(), r.getMerchantPattern(),
                        r.getCategory().getId(), r.getCategory().getName(), r.getCreatedAt()))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(rules));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserRuleResponse>> create(
            @RequestBody CreateUserRuleRequest req,
            Authentication auth) {

        UUID userId = UUID.fromString(auth.getName());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        String pattern = req.merchantPattern().toUpperCase().trim();
        UserRule rule = userRuleRepository.findByUserIdAndMerchantPattern(userId, pattern)
                .orElse(new UserRule());
        rule.setUser(user);
        rule.setMerchantPattern(pattern);
        rule.setCategory(category);
        UserRule saved = userRuleRepository.save(rule);

        return ResponseEntity.ok(ApiResponse.ok(new UserRuleResponse(
                saved.getId(), saved.getMerchantPattern(),
                saved.getCategory().getId(), saved.getCategory().getName(), saved.getCreatedAt())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id, Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        UserRule rule = userRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found"));
        if (!rule.getUser().getId().equals(userId)) throw new AccessDeniedException("Access denied");
        userRuleRepository.delete(rule);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
