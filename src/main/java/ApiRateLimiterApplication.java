import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"config", "controller", "filter", "service"})
public class ApiRateLimiterApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiRateLimiterApplication.class, args);
    }
}
