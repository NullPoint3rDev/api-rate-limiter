package filter;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import service.RateLimiter;

import java.io.IOException;

@Component
class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimiter rateLimiter;
    private final Counter counterAllowed;
    private final Counter counterRejected;

    public RateLimitFilter(RateLimiter rateLimiter, MeterRegistry registry) {
        this.rateLimiter = rateLimiter;
        this.counterAllowed = registry.counter("rate_limit_requests_allowed_total");
        this.counterRejected = registry.counter("rate_limit_requests_rejected_total");
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri == null) return false;
        String path = request.getContextPath() != null && !request.getContextPath().isEmpty()
                ? uri.substring(Math.min(request.getContextPath().length(), uri.length()))
                : uri;
        return path.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String key = request.getRemoteAddr();
        boolean allowed = rateLimiter.tryConsume(key);
        if (!allowed) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Too many requests\"}");
            counterRejected.increment();
            return;
        }
        counterAllowed.increment();
        filterChain.doFilter(request, response);
    }
}
