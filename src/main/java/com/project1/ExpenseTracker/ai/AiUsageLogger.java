package com.project1.ExpenseTracker.ai;

public interface AiUsageLogger {
    void record(Long userId, String feature, String provider, String model,
                Long inputTokens, Long outputTokens, Double estimatedCost,
                long latencyMs, String outcome);
}
