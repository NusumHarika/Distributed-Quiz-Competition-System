package quiz.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class EventLogger {

    private final String processId;

    private final LamportClock clock;

    private final List<EventRecord> eventHistory;

    public EventLogger(String processId) {

        this.processId = processId;
        this.clock = new LamportClock();
        this.eventHistory = new ArrayList<>();
    }

    // 1. Log an internal event.
    public synchronized EventRecord logInternal(
            String description,
            List<String> causalParentIds) {

        long timestamp = clock.tick();

        return createEvent(
            description,
            timestamp,
            "INTERNAL",
            causalParentIds
        );
    }

    // 2. Log a message-sending event.
    public synchronized EventRecord logSend(
            String description,
            List<String> causalParentIds) {

        long timestamp = clock.tick();

        return createEvent(
            description,
            timestamp,
            "SEND",
            causalParentIds
        );
    }

    // 3. Log a message-receiving event.
    public synchronized EventRecord logReceive(
            String description,
            long senderTimestamp,
            List<String> causalParentIds) {

        long timestamp = clock.receive(senderTimestamp);

        return createEvent(
            description,
            timestamp,
            "RECEIVE",
            causalParentIds
        );
    }

    // Common event creation method.
    private EventRecord createEvent(
        String description,
        long timestamp,
        String eventType,
        List<String> causalParentIds) {

        String eventId = UUID.randomUUID().toString();

        // Preserve explicitly supplied causal dependencies.
        List<String> parents = new ArrayList<>();

        if (causalParentIds != null) {
            for (String parentId : causalParentIds) {
                if (parentId != null && !parents.contains(parentId)) {
                    parents.add(parentId);
                }
            }
        }

        // Every event follows the previous event in this process.
        if (!eventHistory.isEmpty()) {
            String previousEventId =
                    eventHistory.get(eventHistory.size() - 1).getEventId();

            if (!parents.contains(previousEventId)) {
                parents.add(previousEventId);
            }
        }

        EventRecord event = new EventRecord(
            eventId,
            processId,
            description,
            timestamp,
            eventType,
            parents
        );

        eventHistory.add(event);

        System.out.println(event);

        return event;
    }

    // Get a snapshot of the event history.
    public synchronized List<EventRecord> getEventHistory() {

        return Collections.unmodifiableList(
            new ArrayList<>(eventHistory)
        );
    }

    // Get current logical clock value.
    public synchronized long getCurrentTimestamp() {
        return clock.getTime();
    }
}