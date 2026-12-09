package com.project1.ExpenseTracker;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Spring context integration test.
 *
 * <p>Uses H2 in-memory database (PostgreSQL compatibility mode) via
 * {@code src/test/resources/application.properties}.
 *
 * <p>All Redis auto-configurations are excluded so no Redis server is
 * required. The only Redis bean the application needs — {@code RedisTemplate}
 * (used by {@code ExpenseSummaryCacheService}) — is replaced with a
 * {@code @MockitoBean} so Spring wires it without a real connection.
 */
@SpringBootTest(
        properties = {
                // Exclude every Redis auto-configuration that tries to open a
                // real connection or requires a ReactiveRedisConnectionFactory.
                "spring.autoconfigure.exclude=" +
                "org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration," +
                "org.springframework.boot.autoconfigure.data.redis.RedisReactiveAutoConfiguration," +
                "org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration," +
                "org.springframework.boot.actuate.autoconfigure.data.redis.RedisHealthContributorAutoConfiguration," +
                "org.springframework.boot.actuate.autoconfigure.data.redis.RedisReactiveHealthContributorAutoConfiguration"
        }
)
class ExpenseTrackerApplicationTests {

    /**
     * Mocks the RedisTemplate bean defined in {@code RedisConfig} so
     * {@code ExpenseSummaryCacheService} is satisfied without a real
     * Redis connection.
     */
    @MockitoBean
    @SuppressWarnings("rawtypes")
    private RedisTemplate redisTemplate;

    @Test
    void contextLoads() {
        // Verifies the Spring application context starts successfully
        // with H2 (PostgreSQL mode) and mocked Redis beans.
    }
}
