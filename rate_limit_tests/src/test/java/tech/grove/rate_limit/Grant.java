package tech.grove.rate_limit;

import java.time.Instant;

public record Grant(Instant timestamp) {

    public Grant() {
        this(Instant.ofEpochMilli(System.currentTimeMillis()));
    }
}
