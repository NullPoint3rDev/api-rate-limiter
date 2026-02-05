package service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

public class RedisRateLimiter implements RateLimiter{
    private StringRedisTemplate redisTemplate;
    private long limit;
    private long windowSizeMillis;
    private final ClassPathResource luaScript = new ClassPathResource("rate-limit.lua");

    public RedisRateLimiter(StringRedisTemplate redisTemplate, long limit, long windowSizeMillis) {
        this.redisTemplate = redisTemplate;
        this.limit = limit;
        this.windowSizeMillis = windowSizeMillis;
    }

    @Override
    public boolean tryConsume(String key) {
        String redisKey = "rateLimit:" + key;
        try {
            String readScript = new String(luaScript.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8);
            RedisScript<Long> redisScript = RedisScript.of(readScript, Long.class);
            Long result = redisTemplate.execute(redisScript, Collections.singletonList(redisKey),
                    String.valueOf(limit),
                    String.valueOf(windowSizeMillis),
                    String.valueOf(System.currentTimeMillis()));
            return result != null && result == 1L;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
