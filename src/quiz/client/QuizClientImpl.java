package quiz.client;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import quiz.remote.QuizClientRemote;
import quiz.common.QuizQuestion;
import quiz.common.ScoreUpdate;
import quiz.common.LamportClock;
import quiz.common.AnswerSubmission;

public class QuizClientImpl extends UnicastRemoteObject
        implements QuizClientRemote {

    private static final long serialVersionUID = 1L;

    private final String participantId;
    private final String processId;
    private final LamportClock clock;

    // Registration event is part of the client's causal history.
    private final String registrationEventId;

    // Stores the latest question event received from the server.
    private String latestQuestionEventId;

    // Indicates whether the quiz has finished.
    private volatile boolean quizEnded = false;

    public QuizClientImpl(
            String participantId,
            String processId,
            LamportClock clock,
            String registrationEventId
    ) throws RemoteException {

        super();

        this.participantId = participantId;
        this.processId = processId;
        this.clock = clock;
        this.registrationEventId = registrationEventId;
    }

    // ==========================================
    // CALLBACK 1: RECEIVE QUESTION
    // ==========================================

    @Override
    public synchronized void receiveQuestion(
            QuizQuestion question,
            long serverTimestamp,
            String serverEventId
    ) throws RemoteException {

        if (quizEnded) {
            return;
        }

        // Update Lamport clock upon receiving callback.
        long timestamp = clock.receive(serverTimestamp);

        // Store event ID for causal tracking.
        latestQuestionEventId = serverEventId;

        System.out.println("\n==================================");
        System.out.println("         NEW QUESTION");
        System.out.println("==================================");

        System.out.println("Client ID: " + processId);
        System.out.println("Server Event ID: " + serverEventId);
        System.out.println("Server Timestamp: " + serverTimestamp);
        System.out.println("Client Logical Clock: " + timestamp);

        System.out.println("Question ID: " + question.getQuestionId());
        System.out.println("\n" + question.getQuestionText());

        System.out.println("\nOptions:");

        List<String> options = question.getOptions();

        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i));
        }

        System.out.println("\nPoints: " + question.getPoints());

        System.out.println("==================================\n");
    }

    // ==========================================
    // CALLBACK 2: RECEIVE SCORE UPDATE
    // ==========================================

    @Override
    public synchronized void receiveScoreUpdate(
            ScoreUpdate update,
            long serverTimestamp,
            String serverEventId
    ) throws RemoteException {

        if (quizEnded) {
            return;
        }

        // Update Lamport clock upon receiving callback.
        long timestamp = clock.receive(serverTimestamp);

        System.out.println("\n==================================");
        System.out.println("         SCORE UPDATE");
        System.out.println("==================================");

        System.out.println("Client ID: " + processId);
        System.out.println("Server Event ID: " + serverEventId);
        System.out.println("Server Timestamp: " + serverTimestamp);
        System.out.println("Client Logical Clock: " + timestamp);

        System.out.println("Score Update: " + update);

        System.out.println("==================================\n");
    }

    // ==========================================
    // CALLBACK 3: QUIZ FINISHED
    // ==========================================

    @Override
    public synchronized void quizFinished(
            String result,
            long serverTimestamp,
            String serverEventId
    ) throws RemoteException {

        if (quizEnded) {
            return;
        }

        // Update Lamport clock upon receiving callback.
        long timestamp = clock.receive(serverTimestamp);

        // Mark quiz as completed.
        quizEnded = true;

        System.out.println("\n==================================");
        System.out.println("          QUIZ FINISHED");
        System.out.println("==================================");

        System.out.println("Client ID: " + processId);
        System.out.println("Server Event ID: " + serverEventId);
        System.out.println("Server Timestamp: " + serverTimestamp);
        System.out.println("Client Logical Clock: " + timestamp);

        System.out.println("\nFinal Result:");
        System.out.println(result);

        System.out.println("==================================");
        System.out.println("Quiz session has ended.");
        System.out.println("Client shutting down automatically.");
        System.out.println("==================================\n");
    }

    // ==========================================
    // CREATE ANSWER SUBMISSION
    // ==========================================

    public synchronized AnswerSubmission createAnswerSubmission(
            String questionId,
            int selectedOption
    ) {

        if (quizEnded) {
            throw new IllegalStateException(
                    "Cannot submit answer. Quiz has already ended."
            );
        }

        // Increment logical clock before sending message.
        long timestamp = clock.tick();

        // Generate unique event ID.
        String eventId = processId + "-" + UUID.randomUUID();

        // Maintain causal parent IDs.
        List<String> causalParentIds = new ArrayList<>();

        // Registration event precedes answer submission.
        causalParentIds.add(registrationEventId);

        // Question reception precedes answer submission.
        if (latestQuestionEventId != null) {
            causalParentIds.add(latestQuestionEventId);
        }

        System.out.println("\n==================================");
        System.out.println("       ANSWER SUBMISSION");
        System.out.println("==================================");

        System.out.println("Participant ID: " + participantId);
        System.out.println("Process ID: " + processId);
        System.out.println("Question ID: " + questionId);
        System.out.println("Selected Option: " + selectedOption);

        System.out.println("Event ID: " + eventId);
        System.out.println("Logical Timestamp: " + timestamp);
        System.out.println("Causal Parent IDs: " + causalParentIds);

        System.out.println("==================================\n");

        return new AnswerSubmission(
                participantId,
                processId,
                questionId,
                selectedOption,
                timestamp,
                eventId,
                causalParentIds
        );
    }

    // ==========================================
    // GET CURRENT CLOCK
    // ==========================================

    public long getCurrentClock() {
        return clock.getTime();
    }

    // ==========================================
    // CHECK QUIZ TERMINATION
    // ==========================================

    public boolean isQuizEnded() {
        return quizEnded;
    }
}