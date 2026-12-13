package quiz.common;

public class LamportClock {

    private long clock;

    // Initially, every process starts at logical time 0.
    public LamportClock() {
        this.clock = 0;
    }

    // Internal event or message-sending event.
    public synchronized long tick() {
        clock++;
        return clock;
    }

    // Message-receiving event.
    public synchronized long receive(long senderTimestamp) {

        if (senderTimestamp < 0) {
            throw new IllegalArgumentException(
                "Timestamp cannot be negative"
            );
        }

        clock = Math.max(clock, senderTimestamp) + 1;

        return clock;
    }

    // Get the current logical clock value.
    public synchronized long getTime() {
        return clock;
    }
}