package com.spendlens.service;

import com.spendlens.domain.Category;
import com.spendlens.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ClassificationService {

    private final RuleEngineService ruleEngine;
    private final GeminiClassifierService geminiService;
    private final CategoryRepository categoryRepository;

    public ClassificationService(RuleEngineService ruleEngine,
                                  GeminiClassifierService geminiService,
                                  CategoryRepository categoryRepository) {
        this.ruleEngine = ruleEngine;
        this.geminiService = geminiService;
        this.categoryRepository = categoryRepository;
    }

    public Category classify(UUID userId, String merchantNormalized) {
        return ruleEngine.classify(userId, merchantNormalized)
                .orElseGet(() -> {
                    Map<String, String> result = geminiService.classifyBatch(List.of(merchantNormalized));
                    String categoryName = result.getOrDefault(merchantNormalized, "Other");
                    return categoryRepository.findByName(categoryName)
                            .orElseGet(() -> categoryRepository.findByName("Other").orElseThrow());
                });
    }

    public Map<String, Category> classifyBatch(UUID userId, List<String> merchants) {
        List<String> needsGemini = merchants.stream()
                .filter(m -> ruleEngine.classify(userId, m).isEmpty())
                .distinct()
                .collect(Collectors.toList());

        Map<String, Category> ruleResults = new HashMap<>();
        for (String m : merchants) {
            ruleResults.put(m, ruleEngine.classify(userId, m).orElse(null));
        }

        if (!needsGemini.isEmpty()) {
            Map<String, String> geminiResults = geminiService.classifyBatch(needsGemini);
            geminiResults.forEach((merchant, catName) -> {
                Category cat = categoryRepository.findByName(catName)
                        .orElseGet(() -> categoryRepository.findByName("Other").orElseThrow());
                ruleResults.put(merchant, cat);
            });
        }

        Category other = categoryRepository.findByName("Other").orElseThrow();
        ruleResults.replaceAll((k, v) -> v == null ? other : v);
        return ruleResults;
    }
}
