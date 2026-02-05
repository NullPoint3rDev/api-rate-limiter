package service;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

public class InMemoryRateLimiter implements RateLimiter {
    private long limit;
    private long windowSizeMillis;
    private final ConcurrentHashMap<String, WindowState> stateByKey = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap<>();

    public InMemoryRateLimiter(long limit, long windowSizeMillis) {
        this.limit = limit;
        this.windowSizeMillis = windowSizeMillis;
    }

    @Override
    public boolean tryConsume(String key) {
        long now = System.currentTimeMillis();
        Object lock = locks.computeIfAbsent(key, k -> new Object());

        synchronized (lock) {
            WindowState state = stateByKey.get(key);
            if(state == null) {
                state = new WindowState(1, now + windowSizeMillis);
                stateByKey.put(key, state);
                return true;
            }

            if(now >= state.getWindowEndMillis()) {
                state = new WindowState(1, now + windowSizeMillis);
                stateByKey.put(key, state);
                return true;
            }

            if(now < state.getWindowEndMillis()) {
                state.setCount(state.getCount() + 1);
                if(state.getCount() > limit) {
                    return false;
                } else {
                    stateByKey.put(key, state);
                    return true;
                }
            }
        }
        return false;
    }
}
