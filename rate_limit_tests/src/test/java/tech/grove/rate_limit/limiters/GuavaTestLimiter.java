package tech.grove.rate_limit.limiters;

import com.google.common.util.concurrent.RateLimiter;
import tech.grove.rate_limit.TestRateLimiter;

import java.time.Duration;

public class GuavaTestLimiter implements TestRateLimiter {

    private final RateLimiter limiter;

    public GuavaTestLimiter(int count, Duration interval){
        limiter = RateLimiter.create(count);
    }

    @Override
    public boolean tryAcquire() {
        return limiter.tryAcquire(1);
    }
}
