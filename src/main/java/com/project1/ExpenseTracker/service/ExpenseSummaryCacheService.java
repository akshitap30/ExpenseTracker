package com.project1.ExpenseTracker.service;

import com.project1.ExpenseTracker.dto.ExpenseSummaryResponse;
import com.project1.ExpenseTracker.repository.ExpenseRepository;
import com.project1.ExpenseTracker.repository.ExpenseSummaryProjection;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Dedicated service for caching expense summaries in Redis.
 *
 * <p>Cache key format: {@code expense:summary:user:{userId}}
 * <p>TTL: 5 minutes (configurable).
 *
 * <h2>Cache-aside strategy</h2>
 * <ol>
 *   <li>Check Redis for a cached summary.</li>
 *   <li>On HIT: return the cached value immediately.</li>
 *   <li>On MISS: query PostgreSQL, cache the result, then return it.</li>
 * </ol>
 *
 * <h2>Redis failure behavior</h2>
 * If Redis is unavailable, any {@link Exception} from Redis operations is
 * caught, logged at WARN level, the {@code expense.cache.errors} metric is
 * incremented, and the method falls back to returning {@code null} (cache miss)
 * or silently skips the cache write/eviction. The calling code in
 * {@link ExpenseService} treats a {@code null} return as a cache miss and
 * queries PostgreSQL instead, so Redis unavailability never causes a 5xx error.
 */
@Service
public class ExpenseSummaryCacheService {

    private static final Logger logger =
            LoggerFactory.getLogger(ExpenseSummaryCacheService.class);

    /** Redis key prefix for expense summaries. */
    public static final String CACHE_PREFIX = "expense:summary:user:";

    /** How long a cached summary lives before Redis evicts it automatically. */
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);

    private final RedisTemplate<String, Object> redisTemplate;
    private final ExpenseRepository expenseRepository;

    // ── Micrometer counters ───────────────────────────────────────────────────
    private final Counter hitCounter;
    private final Counter missCounter;
    private final Counter errorCounter;

    public ExpenseSummaryCacheService(
            RedisTemplate<String, Object> redisTemplate,
            ExpenseRepository expenseRepository,
            MeterRegistry meterRegistry) {

        this.redisTemplate = redisTemplate;
        this.expenseRepository = expenseRepository;

        this.hitCounter = Counter.builder("expense.cache.hits")
                .description("Number of Redis cache hits for expense summaries")
                .register(meterRegistry);

        this.missCounter = Counter.builder("expense.cache.misses")
                .description("Number of Redis cache misses for expense summaries")
                .register(meterRegistry);

        this.errorCounter = Counter.builder("expense.cache.errors")
                .description("Number of Redis errors during expense summary caching")
                .register(meterRegistry);
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Returns the cached expense summary for the given user, or {@code null}
     * if the entry is absent or Redis is unavailable.
     */
    public ExpenseSummaryResponse get(Long userId) {
        String key = buildKey(userId);
        try {
            Object cached = redisTemplate.opsForValue().get(key);
            if (cached instanceof ExpenseSummaryResponse summary) {
                logger.debug("Cache HIT for key: {}", key);
                hitCounter.increment();
                return summary;
            }
            logger.debug("Cache MISS for key: {}", key);
            missCounter.increment();
            return null;
        } catch (Exception ex) {
            logger.warn("Redis GET failed for key: {} — falling back to DB. Cause: {}",
                    key, ex.getMessage());
            errorCounter.increment();
            return null;
        }
    }

    /**
     * Stores the expense summary for the given user in Redis with a 5-minute TTL.
     * Silently skips the write if Redis is unavailable.
     */
    public void put(Long userId, ExpenseSummaryResponse summary) {
        String key = buildKey(userId);
        try {
            redisTemplate.opsForValue().set(key, summary, CACHE_TTL);
            logger.debug("Cached summary for key: {} with TTL {}",
                    key, CACHE_TTL);
        } catch (Exception ex) {
            logger.warn("Redis SET failed for key: {} — cache write skipped. Cause: {}",
                    key, ex.getMessage());
            errorCounter.increment();
        }
    }

    /**
     * Deletes the cached expense summary for the given user from Redis.
     * Silently skips the eviction if Redis is unavailable.
     */
    public void evict(Long userId) {
        String key = buildKey(userId);
        try {
            redisTemplate.delete(key);
            logger.debug("Evicted cache key: {}", key);
        } catch (Exception ex) {
            logger.warn("Redis DELETE failed for key: {} — eviction skipped. Cause: {}",
                    key, ex.getMessage());
            errorCounter.increment();
        }
    }

    /**
     * Computes the expense summary for the given user directly from PostgreSQL
     * — no cache involved. Called by {@link ExpenseService} on a cache miss.
     */
    public ExpenseSummaryResponse computeFromDb(Long userId) {
        ExpenseSummaryProjection projection =
                expenseRepository.getExpenseSummary(userId);
        return new ExpenseSummaryResponse(
                projection.getTotalAmount(),
                projection.getExpenseCount()
        );
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Builds the Redis key for a user's expense summary. */
    public String buildKey(Long userId) {
        return CACHE_PREFIX + userId;
    }
}