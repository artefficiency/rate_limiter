package tech.grove.rate_limit.limiters;

import tech.grove.rate_limit.QueueLimiter;
import tech.grove.rate_limit.ArrayQueue;
import tech.grove.rate_limit.TestRateLimiter;

import java.time.Duration;

public class ArrayRateLimiter implements TestRateLimiter {
    private final QueueLimiter queueLimiter;

    public ArrayRateLimiter(int capacity, Duration interval) {
        queueLimiter = new QueueLimiter(new ArrayQueue(capacity), interval);
    }

    @Override
    public boolean tryAcquire() {
        return queueLimiter.tryAcquire();
    }
}