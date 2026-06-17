package com.spendlens.controller;

import com.spendlens.dto.response.ApiResponse;
import com.spendlens.dto.response.TrendResponse;
import com.spendlens.service.TrendService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trends")
public class TrendController {

    private final TrendService trendService;

    public TrendController(TrendService trendService) {
        this.trendService = trendService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<TrendResponse>> trends(
            @RequestParam(defaultValue = "6") int months,
            Authentication auth) {

        UUID userId = UUID.fromString(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(trendService.getTrends(userId, months)));
    }
}
