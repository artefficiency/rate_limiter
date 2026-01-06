package tech.grove.rate_limit;

public interface TestRateLimiter {
    boolean tryAcquire();
}
