package quiz.common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EventRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String eventId;
    private final String processId;
    private final String description;
    private final long timestamp;
    private final String eventType;
    private final List<String> causalParentIds;

    public EventRecord(
            String eventId,
            String processId,
            String description,
            long timestamp,
            String eventType,
            List<String> causalParentIds) {

        this.eventId = eventId;
        this.processId = processId;
        this.description = description;
        this.timestamp = timestamp;
        this.eventType = eventType;

        this.causalParentIds = Collections.unmodifiableList(
            new ArrayList<>(causalParentIds)
        );
    }

    public String getEventId() {
        return eventId;
    }

    public String getProcessId() {
        return processId;
    }

    public String getDescription() {
        return description;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getEventType() {
        return eventType;
    }

    public List<String> getCausalParentIds() {
        return causalParentIds;
    }

    @Override
    public String toString() {

        return "\nEvent ID: " + eventId +
               "\nProcess ID: " + processId +
               "\nEvent Type: " + eventType +
               "\nDescription: " + description +
               "\nLogical Timestamp: " + timestamp +
               "\nCausal Parents: " + causalParentIds +
               "\n------------------------------";
    }
}