package quiz.common;

import java.util.Collections;

public class ClockTest {

    public static void main(String[] args) {

        EventLogger server =
            new EventLogger("QUIZ_SERVER");

        EventLogger client =
            new EventLogger("PARTICIPANT_1");

        // Server sends question.
        EventRecord e1 = server.logSend(
            "Question distributed",
            null
        );

        // Client receives question.
        EventRecord e2 = client.logReceive(
            "Question received",
            e1.getTimestamp(),
            Collections.singletonList(e1.getEventId())
        );

        // Client submits answer.
        EventRecord e3 = client.logSend(
            "Answer submitted",
            Collections.singletonList(e2.getEventId())
        );

        // Server receives answer.
        EventRecord e4 = server.logReceive(
            "Answer received",
            e3.getTimestamp(),
            Collections.singletonList(e3.getEventId())
        );

        System.out.println("\nFINAL CLOCK VALUES");

        System.out.println(
            "Server: " + server.getCurrentTimestamp()
        );

        System.out.println(
            "Client: " + client.getCurrentTimestamp()
        );
    }
}