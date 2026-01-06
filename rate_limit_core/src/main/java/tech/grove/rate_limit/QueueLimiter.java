package tech.grove.rate_limit;

import java.time.Duration;
import java.util.Optional;

public class QueueLimiter {

    interface Default {
        Now NOW = System::currentTimeMillis;
    }

    private final Queue queue;
    private final long  windowMs;
    private final Now   now;

    public QueueLimiter(Queue queue, Duration window) {
        this(queue, window, null);
    }

    QueueLimiter(Queue queue, Duration windowMs, Now now) {

        if (queue == null) {
            throw new IllegalArgumentException("queue cannot be null");
        }

        if (windowMs.isNegative() || windowMs.isZero()) {
            throw new IllegalArgumentException("period mist be greater then zero");
        }

        this.queue    = queue;
        this.windowMs = windowMs.toMillis();
        this.now      = Optional.ofNullable(now).orElse(Default.NOW);
    }

    public synchronized boolean tryAcquire() {
        var timestamp    = now.nowMillis();
        var minTimestamp = timestamp - windowMs;

        queue.trimTo(minTimestamp);

        return queue.tryEnqueue(timestamp);
    }

    public interface Queue {

        void trimTo(long minTimestamp);

        boolean tryEnqueue(long timestamp);
    }

    public interface Now {
        long nowMillis();
    }
}
