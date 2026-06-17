package com.spendlens.controller;

import com.spendlens.dto.response.ApiResponse;
import com.spendlens.dto.response.DashboardResponse;
import com.spendlens.repository.TransactionRepository;
import com.spendlens.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final TransactionRepository transactionRepository;

    public DashboardController(DashboardService dashboardService,
                                TransactionRepository transactionRepository) {
        this.dashboardService = dashboardService;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> dashboard(
            @RequestParam(required = false) String month,
            Authentication auth) {

        UUID userId = UUID.fromString(auth.getName());
        YearMonth ym;
        if (month != null) {
            try {
                ym = YearMonth.parse(month);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid month format. Expected YYYY-MM, got: " + month);
            }
        } else {
            // Default to the most recent month that has data, fall back to current month
            ym = transactionRepository.findLatestTxDateByUserId(userId)
                    .map(YearMonth::from)
                    .orElse(YearMonth.now());
        }
        DashboardResponse response = dashboardService.getDashboard(userId, ym);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
