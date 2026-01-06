package tech.grove.rate_limit;

import java.time.Instant;

public record SecondTickets(int count, Instant from, Instant to) {
    @Override
    public String toString() {
        return "(SecondTickets) Count: %s, From: %s, To: %s".formatted(count, from, to);
    }
}
