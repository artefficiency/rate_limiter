package tech.grove.rate_limit;

import java.time.Instant;

public record Ticket(Instant timestamp) {

    public Ticket() {
        this(Instant.ofEpochMilli(System.currentTimeMillis()));
    }
}
