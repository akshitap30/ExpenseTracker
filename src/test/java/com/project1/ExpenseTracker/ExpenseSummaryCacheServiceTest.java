package com.project1.ExpenseTracker;

import com.project1.ExpenseTracker.dto.ExpenseSummaryResponse;
import com.project1.ExpenseTracker.repository.ExpenseRepository;
import com.project1.ExpenseTracker.repository.ExpenseSummaryProjection;
import com.project1.ExpenseTracker.service.ExpenseSummaryCacheService;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ExpenseSummaryCacheService}.
 *
 * Redis is mocked — no real Redis server required.
 * Micrometer uses {@link SimpleMeterRegistry} for easy counter assertions.
 */
@ExtendWith(MockitoExtension.class)
class ExpenseSummaryCacheServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOps;

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private ExpenseSummaryProjection projection;

    private SimpleMeterRegistry meterRegistry;
    private ExpenseSummaryCacheService cacheService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        // NOTE: do NOT stub redisTemplate.opsForValue() here globally —
        // tests that call evict() or buildKey() don't use opsForValue(),
        // and Mockito strict mode would flag it as an unnecessary stubbing.
        cacheService = new ExpenseSummaryCacheService(
                redisTemplate, expenseRepository, meterRegistry);
    }

    // ── get() ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("get: cache HIT — returns cached summary and increments hit counter")
    void get_cacheHit_returnsValue_incrementsHitCounter() {
        // ARRANGE
        Long userId = 1L;
        String key = ExpenseSummaryCacheService.CACHE_PREFIX + userId;
        ExpenseSummaryResponse summary = new ExpenseSummaryResponse(5000.0, 3L);

        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get(key)).thenReturn(summary);

        // ACT
        ExpenseSummaryResponse result = cacheService.get(userId);

        // ASSERT
        assertNotNull(result);
        assertEquals(5000.0, result.getTotalAmount());
        assertEquals(3L, result.getExpenseCount());

        assertEquals(1.0, meterRegistry.counter("expense.cache.hits").count());
        assertEquals(0.0, meterRegistry.counter("expense.cache.misses").count());
        assertEquals(0.0, meterRegistry.counter("expense.cache.errors").count());
    }

    @Test
    @DisplayName("get: cache MISS — returns null and increments miss counter")
    void get_cacheMiss_returnsNull_incrementsMissCounter() {
        // ARRANGE
        Long userId = 2L;
        String key = ExpenseSummaryCacheService.CACHE_PREFIX + userId;

        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get(key)).thenReturn(null);

        // ACT
        ExpenseSummaryResponse result = cacheService.get(userId);

        // ASSERT
        assertNull(result);

        assertEquals(0.0, meterRegistry.counter("expense.cache.hits").count());
        assertEquals(1.0, meterRegistry.counter("expense.cache.misses").count());
        assertEquals(0.0, meterRegistry.counter("expense.cache.errors").count());
    }

    @Test
    @DisplayName("get: Redis exception — returns null and increments error counter")
    void get_redisException_returnsNull_incrementsErrorCounter() {
        // ARRANGE
        Long userId = 3L;

        when(redisTemplate.opsForValue()).thenThrow(new RuntimeException("Redis connection refused"));

        // ACT — must NOT throw
        ExpenseSummaryResponse result = cacheService.get(userId);

        // ASSERT
        assertNull(result);

        assertEquals(0.0, meterRegistry.counter("expense.cache.hits").count());
        assertEquals(0.0, meterRegistry.counter("expense.cache.misses").count());
        assertEquals(1.0, meterRegistry.counter("expense.cache.errors").count());
    }

    // ── put() ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("put: stores summary in Redis with TTL")
    void put_storesSummaryWithTtl() {
        // ARRANGE
        Long userId = 1L;
        String key = ExpenseSummaryCacheService.CACHE_PREFIX + userId;
        ExpenseSummaryResponse summary = new ExpenseSummaryResponse(8000.0, 6L);

        when(redisTemplate.opsForValue()).thenReturn(valueOps);

        // ACT
        cacheService.put(userId, summary);

        // ASSERT — Redis SET must be called with the correct key, value, and TTL
        verify(valueOps).set(eq(key), eq(summary), eq(Duration.ofMinutes(5)));
    }

    @Test
    @DisplayName("put: Redis exception — swallowed silently (increments error counter)")
    void put_redisException_doesNotThrow_incrementsErrorCounter() {
        // ARRANGE
        Long userId = 4L;
        String key = ExpenseSummaryCacheService.CACHE_PREFIX + userId;
        ExpenseSummaryResponse summary = new ExpenseSummaryResponse(1000.0, 1L);

        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        doThrow(new RuntimeException("Redis write failed"))
                .when(valueOps).set(eq(key), eq(summary), any(Duration.class));

        // ACT — must NOT throw; cache write failure should be swallowed
        assertDoesNotThrow(() -> cacheService.put(userId, summary));

        assertEquals(1.0, meterRegistry.counter("expense.cache.errors").count());
    }

    // ── evict() ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("evict: deletes the correct Redis key")
    void evict_deletesCorrectKey() {
        // ARRANGE
        Long userId = 5L;
        String expectedKey = ExpenseSummaryCacheService.CACHE_PREFIX + userId;

        // ACT
        cacheService.evict(userId);

        // ASSERT
        verify(redisTemplate).delete(expectedKey);
    }

    @Test
    @DisplayName("evict: Redis exception — swallowed silently (increments error counter)")
    void evict_redisException_doesNotThrow_incrementsErrorCounter() {
        // ARRANGE
        Long userId = 6L;
        String key = ExpenseSummaryCacheService.CACHE_PREFIX + userId;

        when(redisTemplate.delete(key)).thenThrow(new RuntimeException("Redis delete failed"));

        // ACT — must NOT throw; eviction failure must not break the write operation
        assertDoesNotThrow(() -> cacheService.evict(userId));

        assertEquals(1.0, meterRegistry.counter("expense.cache.errors").count());
    }

    // ── computeFromDb() ───────────────────────────────────────────────────────

    @Test
    @DisplayName("computeFromDb: queries PostgreSQL and maps projection to DTO")
    void computeFromDb_queriesPostgresAndReturnsSummary() {
        // ARRANGE
        Long userId = 1L;
        when(expenseRepository.getExpenseSummary(userId)).thenReturn(projection);
        when(projection.getTotalAmount()).thenReturn(15000.0);
        when(projection.getExpenseCount()).thenReturn(10L);

        // ACT
        ExpenseSummaryResponse result = cacheService.computeFromDb(userId);

        // ASSERT
        assertNotNull(result);
        assertEquals(15000.0, result.getTotalAmount());
        assertEquals(10L, result.getExpenseCount());

        verify(expenseRepository).getExpenseSummary(userId);
    }

    // ── buildKey() ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("buildKey: produces correct Redis key format")
    void buildKey_producesCorrectKeyFormat() {
        String key = cacheService.buildKey(42L);
        assertEquals("expense:summary:user:42", key);
    }
}
