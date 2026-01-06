package tech.grove.rate_limit.limiters;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import tech.grove.rate_limit.TestRateLimiter;

import java.time.Duration;

public class Bucket4jTestLimiter implements TestRateLimiter {

    private final Bucket bucket;

    public Bucket4jTestLimiter(int capacity, Duration interval) {
        bucket = Bucket.builder()
                .addLimit(Bandwidth.simple(capacity, interval))
                .build();
    }

    @Override
    public boolean tryAcquire() {
        return bucket.tryConsume(1);
    }
}