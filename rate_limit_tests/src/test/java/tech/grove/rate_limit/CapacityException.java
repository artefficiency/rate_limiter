package tech.grove.rate_limit;

public class CapacityException extends RuntimeException {
    public CapacityException(SecondTickets secondTickets, int allowed) {
        super("There were %s tickets between %s and %s instead of %s allowed"
                      .formatted(
                              secondTickets.count(),
                              secondTickets.from(),
                              secondTickets.to(),
                              allowed));
    }
}