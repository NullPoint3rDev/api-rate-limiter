package service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class InMemoryRateLimiterTest {

    private InMemoryRateLimiter limiter;

    @BeforeEach
    void setUp() {
        limiter = new InMemoryRateLimiter(2, 60_000);
    }

    @Test
    public void whenUnderLimit_permitsRequests() {
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertFalse(limiter.tryConsume("user1"));
    }

    @Test
    public void differentKeys_haveSeparateLimits() {
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertFalse(limiter.tryConsume("user1"));

        Assertions.assertTrue(limiter.tryConsume("user2"));
        Assertions.assertTrue(limiter.tryConsume("user2"));
        Assertions.assertFalse(limiter.tryConsume("user2"));
    }

    @Test
    public void afterWindowExpires_limitResets() throws InterruptedException {
        limiter = new InMemoryRateLimiter(2, 200);
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertFalse(limiter.tryConsume("user1"));

        Thread.sleep(250);

        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertTrue(limiter.tryConsume("user1"));
        Assertions.assertFalse(limiter.tryConsume("user1"));
    }
}
