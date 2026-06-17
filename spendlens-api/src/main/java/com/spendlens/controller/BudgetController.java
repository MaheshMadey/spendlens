package com.spendlens.controller;

import com.spendlens.domain.Budget;
import com.spendlens.domain.Category;
import com.spendlens.domain.User;
import com.spendlens.dto.request.BudgetRequest;
import com.spendlens.dto.response.ApiResponse;
import com.spendlens.dto.response.BudgetResponse;
import com.spendlens.exception.AccessDeniedException;
import com.spendlens.exception.ResourceNotFoundException;
import com.spendlens.repository.BudgetRepository;
import com.spendlens.repository.CategoryRepository;
import com.spendlens.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/budgets")
public class BudgetController {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public BudgetController(BudgetRepository budgetRepository,
                             CategoryRepository categoryRepository,
                             UserRepository userRepository) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    @GetMapping
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> list(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        List<BudgetResponse> budgets = budgetRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(budgets));
    }

    @Transactional
    @PostMapping
    public ResponseEntity<ApiResponse<BudgetResponse>> create(
            @RequestBody BudgetRequest req, Authentication auth) {

        UUID userId = UUID.fromString(auth.getName());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Budget budget = budgetRepository.findByUserIdAndCategoryId(userId, req.categoryId())
                .orElse(new Budget());
        budget.setUser(user);
        budget.setCategory(category);
        budget.setMonthlyLimit(req.monthlyLimit());
        Budget saved = budgetRepository.save(budget);

        return ResponseEntity.ok(ApiResponse.ok(toResponse(saved)));
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BudgetResponse>> update(
            @PathVariable UUID id,
            @RequestBody BudgetRequest req,
            Authentication auth) {

        UUID userId = UUID.fromString(auth.getName());
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));
        if (!budget.getUser().getId().equals(userId)) throw new AccessDeniedException("Access denied");

        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        budget.setCategory(category);
        budget.setMonthlyLimit(req.monthlyLimit());
        Budget saved = budgetRepository.save(budget);

        return ResponseEntity.ok(ApiResponse.ok(toResponse(saved)));
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id, Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));
        if (!budget.getUser().getId().equals(userId)) throw new AccessDeniedException("Access denied");
        budgetRepository.delete(budget);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    private BudgetResponse toResponse(Budget b) {
        return new BudgetResponse(b.getId(), b.getCategory().getId(),
                b.getCategory().getName(), b.getMonthlyLimit(), b.getCreatedAt(), b.getUpdatedAt());
    }
}
