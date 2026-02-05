package service;

public interface RateLimiter {
    boolean tryConsume(String key);
}
