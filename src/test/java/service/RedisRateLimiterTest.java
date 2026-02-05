package service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Set;

/**
 * Integration tests with Redis in Docker. Require Docker and network access to pull images.
 * Run with: RUN_REDIS_IT=true ./gradlew test
 * Without the variable these tests are skipped so the build passes (e.g. when offline or Docker pull fails).
 */
@EnabledIfEnvironmentVariable(named = "RUN_REDIS_IT", matches = "true")
@Testcontainers
public class RedisRateLimiterTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    private static StringRedisTemplate redisTemplate;
    private static RedisRateLimiter limiter;

    @BeforeAll
    static void setUp() {
        LettuceConnectionFactory factory = new LettuceConnectionFactory(redis.getHost(),
                redis.getMappedPort(6379));
        factory.afterPropertiesSet();
        redisTemplate = new StringRedisTemplate(factory);
        limiter = new RedisRateLimiter(redisTemplate, 2, 60_000);
    }

    @BeforeEach
    void flushRateLimitKeys() {
        Set<String> keys = redisTemplate.keys("rateLimit:*");
        if(keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    @Test
    void whenUnderLimit_permitsRequests() {
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertFalse(limiter.tryConsume("user1"));
    }

    @Test
    void differentKeys_haveSeparateLimits() {
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertFalse(limiter.tryConsume("user1"));

        Assertions.assertTrue(limiter.tryConsume("user2"));
        Assertions.assertTrue(limiter.tryConsume("user2"));
        Assertions.assertFalse(limiter.tryConsume("user2"));
    }


}
