package config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import service.InMemoryRateLimiter;
import service.RateLimiter;
import service.RedisRateLimiter;

@Configuration
@EnableConfigurationProperties(RateLimitProperties.class)
public class RateLimitConfig {

    private final RateLimitProperties rateLimitProperties;

    public RateLimitConfig(RateLimitProperties rateLimitProperties) {
        this.rateLimitProperties = rateLimitProperties;
    }

    @Bean
    @Profile("!redis")
    public RateLimiter rateLimiter(RateLimitProperties properties) {
        return new InMemoryRateLimiter(properties.getLimit(),
                properties.getWindowSize().toMillis());
    }

    @Bean
    @Profile("redis")
    public RateLimiter redisRateLimiter(RateLimitProperties properties, StringRedisTemplate redisTemplate) {
        return new RedisRateLimiter(redisTemplate, properties.getLimit(), properties.getWindowSize()
                .toMillis());
    }
}
