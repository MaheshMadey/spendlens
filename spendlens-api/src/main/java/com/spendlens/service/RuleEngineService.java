package com.spendlens.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spendlens.domain.Category;
import com.spendlens.domain.UserRule;
import com.spendlens.repository.CategoryRepository;
import com.spendlens.repository.UserRuleRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class RuleEngineService {

    private final UserRuleRepository userRuleRepository;
    private final CategoryRepository categoryRepository;
    private List<Map<String, String>> systemRules;

    public RuleEngineService(UserRuleRepository userRuleRepository,
                              CategoryRepository categoryRepository) {
        this.userRuleRepository = userRuleRepository;
        this.categoryRepository = categoryRepository;
    }

    @PostConstruct
    void loadSystemRules() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        systemRules = mapper.readValue(
                new ClassPathResource("merchant-rules.json").getInputStream(),
                new TypeReference<>() {});
    }

    public Optional<Category> classify(UUID userId, String merchantNormalized) {
        List<UserRule> userRules = userRuleRepository.findByUserIdOrderByCreatedAtDesc(userId);
        for (UserRule rule : userRules) {
            if (merchantNormalized.contains(rule.getMerchantPattern())) {
                return Optional.of(rule.getCategory());
            }
        }

        for (Map<String, String> rule : systemRules) {
            String pattern = rule.get("pattern").toUpperCase();
            if (merchantNormalized.contains(pattern)) {
                return categoryRepository.findByName(rule.get("category"));
            }
        }

        return Optional.empty();
    }
}
