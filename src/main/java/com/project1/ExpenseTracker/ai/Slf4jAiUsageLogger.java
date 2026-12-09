package com.project1.ExpenseTracker.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.time.Instant;

@Component
public class Slf4jAiUsageLogger implements AiUsageLogger {
    private static final Logger log = LoggerFactory.getLogger("ai.usage");
    @Override
    public void record(Long userId, String feature, String provider, String model,
                       Long inputTokens, Long outputTokens, Double estimatedCost,
                       long latencyMs, String outcome) {
        log.info("AI usage userId={} feature={} provider={} model={} inputTokens={} outputTokens={} estimatedCost={} latencyMs={} outcome={} timestamp={}",
                userId, feature, provider, model, inputTokens, outputTokens,
                estimatedCost, latencyMs, outcome, Instant.now());
    }
}
