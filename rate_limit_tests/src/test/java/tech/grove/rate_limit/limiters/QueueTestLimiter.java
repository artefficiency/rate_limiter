package tech.grove.rate_limit.limiters;

import tech.grove.rate_limit.QueueLimiterObsolete;
import tech.grove.rate_limit.TestRateLimiter;

import java.time.Duration;

public class QueueTestLimiter implements TestRateLimiter {
    private final QueueLimiterObsolete limiter;

    public QueueTestLimiter(int capacity, Duration interval) {
        limiter = new QueueLimiterObsolete(capacity, interval);
    }

    @Override
    public boolean tryAcquire() {
        return limiter.tryAcquire();
    }
}
