package tech.grove.rate_limit;

import java.time.Duration;
import java.util.LinkedList;
import java.util.Queue;

public class QueueLimiterObsolete {

    private final Queue<Long> queue = new LinkedList<>();

    private final int  limit;
    private final long windowMs;

    public QueueLimiterObsolete(int limit, Duration window) {
        this.limit    = limit;
        this.windowMs = window.toMillis();
    }

    public boolean tryAcquire() {
        var timestamp    = System.currentTimeMillis();
        var minTimestamp = timestamp - windowMs;

        while (!queue.isEmpty() && queue.peek() < minTimestamp) {
            queue.poll();
        }

        if (queue.size() < limit) {
            queue.add(timestamp);
            return true;
        } else {
            return false;
        }
    }
}