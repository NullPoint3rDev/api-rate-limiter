package config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "rate-limit")
@Data
public class RateLimitProperties {
    private int limit;
    private Duration windowSize;
}
