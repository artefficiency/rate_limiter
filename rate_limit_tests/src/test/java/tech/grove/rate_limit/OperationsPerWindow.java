package tech.grove.rate_limit;

import java.time.Duration;
import java.time.Instant;

import static tech.grove.rate_limit.OperationsPerWindow.Constant.*;

public record OperationsPerWindow(Instant timestamp, int count) {

    interface Constant {
        Duration SECOND = Duration.ofSeconds(1);
    }

    public Instant from() {
        return to().minus(SECOND);
    }

    public Instant to() {
        return timestamp;
    }
}
