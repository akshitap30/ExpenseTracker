package com.project1.ExpenseTracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project1.ExpenseTracker.ai.*;
import com.project1.ExpenseTracker.dto.MonthlySummaryResponse;
import com.project1.ExpenseTracker.entity.User;
import com.project1.ExpenseTracker.exception.InvalidMonthException;
import com.project1.ExpenseTracker.repository.ExpenseRepository;
import com.project1.ExpenseTracker.repository.MonthlyCategoryProjection;
import com.project1.ExpenseTracker.repository.UserRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AiSummaryService {
    private static final Logger log = LoggerFactory.getLogger(AiSummaryService.class);
    private static final String FEATURE = "MONTHLY_SUMMARY";
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final AiClient aiClient;
    private final AiProperties aiProperties;
    private final AiUsageLogger usageLogger;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public AiSummaryService(ExpenseRepository expenseRepository, UserRepository userRepository,
                            AiClient aiClient, AiProperties aiProperties, AiUsageLogger usageLogger,
                            ObjectMapper objectMapper, Validator validator) {
        this.expenseRepository = expenseRepository; this.userRepository = userRepository;
        this.aiClient = aiClient; this.aiProperties = aiProperties; this.usageLogger = usageLogger;
        this.objectMapper = objectMapper; this.validator = validator;
    }

    public MonthlySummaryResponse summarize(String requestedMonth) {
        final YearMonth month;
        try {
            if (requestedMonth == null || !requestedMonth.matches("\\d{4}-(0[1-9]|1[0-2])")) throw new DateTimeParseException("Invalid month", String.valueOf(requestedMonth), 0);
            month = YearMonth.parse(requestedMonth);
        } catch (DateTimeParseException ex) { throw new InvalidMonthException("month must use YYYY-MM format"); }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName() == null || "anonymousUser".equals(auth.getName()))
            throw new AuthenticationCredentialsNotFoundException("Authentication is required");
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Authenticated user was not found"));

        List<MonthlyCategoryProjection> rows = expenseRepository.getMonthlyCategoryBreakdown(
                user.getId(), month.atDay(1), month.plusMonths(1).atDay(1));
        Map<String, Double> breakdown = new LinkedHashMap<>();
        long count = 0;
        double total = 0;
        for (MonthlyCategoryProjection row : rows) {
            double amount = row.getTotalAmount() == null ? 0 : row.getTotalAmount();
            breakdown.put(row.getCategory() == null ? "Uncategorized" : row.getCategory(), amount);
            total += amount;
            count += row.getExpenseCount() == null ? 0 : row.getExpenseCount();
        }
        String topCategory = rows.isEmpty() ? "None" : (rows.get(0).getCategory() == null ? "Uncategorized" : rows.get(0).getCategory());
        if (count == 0) return new MonthlySummaryResponse(requestedMonth, 0.0, "None", List.of(), List.of(), breakdown, false, "NO_EXPENSES");

        String input;
        try {
            input = objectMapper.writeValueAsString(Map.of("month", requestedMonth, "totalSpent", total,
                    "expenseCount", count, "categoryBreakdown", breakdown));
        } catch (Exception ex) { return fallback(requestedMonth, total, topCategory, breakdown); }

        long start = System.nanoTime();
        Long inputTokens = null, outputTokens = null;
        String outcome = "FAILURE";
        try {
            log.info("AI request started feature={} provider={} model={}", FEATURE, aiProperties.getProvider(), aiProperties.getModel());
            AiResult result = aiClient.generateMonthlySummary(input);
            inputTokens = result.inputTokens(); outputTokens = result.outputTokens();
            MonthlySummaryResponse aiResponse = objectMapper.readValue(result.json(), MonthlySummaryResponse.class);
            aiResponse.setCategoryBreakdown(breakdown);
            aiResponse.setTopCategory(topCategory);
            aiResponse.setAiGenerated(true);
            aiResponse.setSummaryStatus("AI_GENERATED");
            Set<ConstraintViolation<MonthlySummaryResponse>> violations = validator.validate(aiResponse);
            if (!violations.isEmpty()) throw new IllegalArgumentException("AI response failed schema validation");
            if (!requestedMonth.equals(aiResponse.getMonth()) || !Double.valueOf(total).equals(aiResponse.getTotalSpent()))
                throw new IllegalArgumentException("AI response conflicts with calculated monthly totals");
            outcome = "SUCCESS";
            return aiResponse;
        } catch (Exception ex) {
            log.warn("AI summary unavailable feature={} reason={}", FEATURE, ex.getClass().getSimpleName());
            return fallback(requestedMonth, total, topCategory, breakdown);
        } finally {
            long latencyMs = (System.nanoTime() - start) / 1_000_000;
            Double cost = null;
            if (inputTokens != null && outputTokens != null && aiProperties.getInputCostPerMillion() != null && aiProperties.getOutputCostPerMillion() != null)
                cost = (inputTokens * aiProperties.getInputCostPerMillion() + outputTokens * aiProperties.getOutputCostPerMillion()) / 1_000_000d;
            usageLogger.record(user.getId(), FEATURE, aiProperties.getProvider(), aiProperties.getModel(), inputTokens, outputTokens, cost, latencyMs, outcome);
            log.info("AI request completed feature={} latencyMs={} outcome={} inputTokens={} outputTokens={}", FEATURE, latencyMs, outcome, inputTokens, outputTokens);
        }
    }

    private MonthlySummaryResponse fallback(String month, double total, String topCategory, Map<String, Double> breakdown) {
        List<String> insights = List.of("AI-generated insights are unavailable; totals are based on recorded expenses.");
        return new MonthlySummaryResponse(month, total, topCategory, insights, List.of(), breakdown, false, "AI_UNAVAILABLE");
    }
}
