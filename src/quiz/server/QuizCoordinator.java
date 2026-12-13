package quiz.server;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import java.util.*;

import quiz.common.*;
import quiz.remote.*;

import quiz.common.EventLogger;
import quiz.common.EventRecord;

public class QuizCoordinator extends UnicastRemoteObject
        implements QuizRemote {

    private static final long serialVersionUID = 1L;

    private final Map<String, QuizClientRemote> participants;
    private final Map<String, Integer> scores;

    private final Map<String, Set<String>> answeredQuestions;

    private final List<QuizQuestion> questions;
    private final Map<String, Integer> answerKey;

    private final int expectedParticipants;

    private final EventLogger eventLogger;

    private int currentQuestionIndex = -1;

    private boolean quizStarted = false;
    private boolean quizFinished = false;

    private String lastCauseEventId = null;

    public QuizCoordinator(
            int expectedParticipants,
            List<QuizQuestion> questions,
            Map<String, Integer> answerKey,
            EventLogger eventLogger
    ) throws RemoteException {

        super();

        this.expectedParticipants = expectedParticipants;
        this.questions = new ArrayList<>(questions);
        this.answerKey = new HashMap<>(answerKey);
        this.eventLogger = eventLogger;

        participants = new LinkedHashMap<>();
        scores = new LinkedHashMap<>();
        answeredQuestions = new HashMap<>();

        System.out.println("Quiz Coordinator initialized.");
        System.out.println("Expected participants: "
                + expectedParticipants);
    }

    // ------------------------------------------------
    // PARTICIPANT REGISTRATION
    // ------------------------------------------------

    @Override
    public synchronized RegistrationResult registerParticipant(
            String participantId,
            String participantName,
            QuizClientRemote callback,
            long clientTimestamp,
            String clientEventId
    ) throws RemoteException {

        List<String> parents = new ArrayList<>();
        parents.add(clientEventId);

        EventRecord receiveEvent = eventLogger.logReceive(
                "Received registration from " + participantId,
                clientTimestamp,
                parents
        );

        lastCauseEventId = receiveEvent.getEventId();

        System.out.println("\n[SERVER] Registration request received");
        System.out.println("Participant: " + participantName);
        System.out.println("Process ID: " + participantId);
        System.out.println("Client timestamp: " + clientTimestamp);
        System.out.println("Server receive timestamp: "
                + receiveEvent.getTimestamp());

        if (quizStarted) {
            return new RegistrationResult(
                    false,
                    "Registration closed. Quiz has already started."
            );
        }

        if (participantId == null || participantId.trim().isEmpty()
                || participantName == null
                || participantName.trim().isEmpty()
                || callback == null) {

            return new RegistrationResult(
                    false,
                    "Invalid registration information."
            );
        }

        if (participants.containsKey(participantId)) {
            return new RegistrationResult(
                    false,
                    "Participant ID already registered."
            );
        }

        if (participants.size() >= expectedParticipants) {
            return new RegistrationResult(
                    false,
                    "Maximum participant limit reached."
            );
        }

        participants.put(participantId, callback);
        scores.put(participantId, 0);

        answeredQuestions.put(
                participantId,
                new HashSet<String>()
        );

        eventLogger.logInternal(
                "Participant registered: " + participantId,
                Collections.singletonList(receiveEvent.getEventId())
        );

        System.out.println("[SERVER] Participant registered successfully.");
        System.out.println("[SERVER] Total participants: "
                + participants.size());

        if (participants.size() == expectedParticipants) {
            startQuiz();
        }

        return new RegistrationResult(
                true,
                "Registration successful. Welcome " + participantName
        );
    }

    // ------------------------------------------------
    // START QUIZ
    // ------------------------------------------------

    private void startQuiz() {

        if (quizStarted || questions.isEmpty()) {
            return;
        }

        quizStarted = true;
        currentQuestionIndex = 0;

        EventRecord startEvent = eventLogger.logInternal(
                "Quiz started",
                lastCauseEventId == null
                        ? Collections.<String>emptyList()
                        : Collections.singletonList(lastCauseEventId)
        );

        lastCauseEventId = startEvent.getEventId();

        System.out.println("\n================================");
        System.out.println("       QUIZ HAS STARTED");
        System.out.println("================================");

        distributeCurrentQuestion();
    }

    // ------------------------------------------------
    // DISTRIBUTE QUESTION
    // ------------------------------------------------

    private void distributeCurrentQuestion() {

        if (currentQuestionIndex < 0
                || currentQuestionIndex >= questions.size()) {
            finishQuiz();
            return;
        }

        QuizQuestion question = questions.get(currentQuestionIndex);

        System.out.println("\n[SERVER] Distributing question: "
                + question.getQuestionId());

        for (Map.Entry<String, QuizClientRemote> entry
                : participants.entrySet()) {

            String participantId = entry.getKey();
            QuizClientRemote callback = entry.getValue();

            try {

                EventRecord sendEvent = eventLogger.logSend(
                        "Sending question "
                                + question.getQuestionId()
                                + " to " + participantId,

                        lastCauseEventId == null
                                ? Collections.<String>emptyList()
                                : Collections.singletonList(
                                        lastCauseEventId
                                )
                );

                System.out.println(
                        "[SERVER] Question sent to " + participantId
                                + " | Lamport timestamp: "
                                + sendEvent.getTimestamp()
                );

                callback.receiveQuestion(
                        question,
                        sendEvent.getTimestamp(),
                        sendEvent.getEventId()
                );

            } catch (RemoteException e) {

                System.out.println(
                        "[SERVER] Could not deliver question to "
                                + participantId
                );

                eventLogger.logInternal(
                        "Question delivery failed for " + participantId,
                        Collections.<String>emptyList()
                );
            }
        }
    }

    // ------------------------------------------------
    // RECEIVE AND PROCESS ANSWER
    // ------------------------------------------------

    @Override
    public synchronized SubmissionResult submitAnswer(
            AnswerSubmission submission
    ) throws RemoteException {

        if (submission == null) {
            return new SubmissionResult(
                    false,
                    "Empty submission.",
                    0
            );
        }

        List<String> parents =
                submission.getCausalParentIds();

        if (submission.getSenderEventId() != null) {
            parents.add(submission.getSenderEventId());
        }

        EventRecord receiveEvent = eventLogger.logReceive(
                "Received answer from "
                        + submission.getParticipantId(),
                submission.getSenderTimestamp(),
                parents
        );

        lastCauseEventId = receiveEvent.getEventId();

        String participantId = submission.getParticipantId();
        String questionId = submission.getQuestionId();

        System.out.println("\n[SERVER] Answer received");
        System.out.println("Participant: " + participantId);
        System.out.println("Client process: "
                + submission.getProcessId());
        System.out.println("Question: " + questionId);
        System.out.println("Selected option: "
                + submission.getSelectedOption());
        System.out.println("Client timestamp: "
                + submission.getSenderTimestamp());
        System.out.println("Server receive timestamp: "
                + receiveEvent.getTimestamp());

        if (!quizStarted || quizFinished) {
            return new SubmissionResult(
                    false,
                    "Quiz is not accepting answers.",
                    getScore(participantId)
            );
        }

        if (!participants.containsKey(participantId)) {
            return new SubmissionResult(
                    false,
                    "Unknown participant.",
                    0
            );
        }

        QuizQuestion currentQuestion =
                questions.get(currentQuestionIndex);

        if (!currentQuestion.getQuestionId().equals(questionId)) {
            return new SubmissionResult(
                    false,
                    "Submission is not for the current question.",
                    getScore(participantId)
            );
        }

        Set<String> answered =
                answeredQuestions.get(participantId);

        if (answered.contains(questionId)) {
            return new SubmissionResult(
                    false,
                    "Duplicate answer submission rejected.",
                    getScore(participantId)
            );
        }

        if (submission.getSelectedOption() < 1
                || submission.getSelectedOption()
                > currentQuestion.getOptions().size()) {

            return new SubmissionResult(
                    false,
                    "Invalid option selected.",
                    getScore(participantId)
            );
        }

        // Mark this participant as having answered.
        answered.add(questionId);

        int correctOption = answerKey.get(questionId);

        boolean correct =
                submission.getSelectedOption() == correctOption;

        if (correct) {
            int updatedScore = scores.get(participantId)
                    + currentQuestion.getPoints();

            scores.put(participantId, updatedScore);
        }

        int currentScore = scores.get(participantId);

        eventLogger.logInternal(
                "Answer processed for " + participantId
                        + ", correct = " + correct,
                Collections.singletonList(receiveEvent.getEventId())
        );

        System.out.println("[SERVER] Answer processed.");
        System.out.println("Correct: " + correct);
        System.out.println("Updated score: " + currentScore);

        // Send updated score to all participants.
        broadcastScoreUpdate(
                participantId,
                questionId,
                currentScore,
                correct,
                receiveEvent.getEventId()
        );

        // Move to the next question when everyone has answered.
        if (allParticipantsAnswered(questionId)) {

            System.out.println(
                    "\n[SERVER] All participants answered "
                            + questionId
            );

            currentQuestionIndex++;

            if (currentQuestionIndex < questions.size()) {
                distributeCurrentQuestion();
            } else {
                finishQuiz();
            }
        }

        return new SubmissionResult(
                true,
                correct ? "Correct answer!" : "Incorrect answer.",
                currentScore
        );
    }

    // ------------------------------------------------
    // CHECK WHETHER EVERYONE HAS ANSWERED
    // ------------------------------------------------

    private boolean allParticipantsAnswered(String questionId) {

        for (String participantId : participants.keySet()) {

            Set<String> answered =
                    answeredQuestions.get(participantId);

            if (answered == null || !answered.contains(questionId)) {
                return false;
            }
        }

        return !participants.isEmpty();
    }

    // ------------------------------------------------
    // BROADCAST SCORE UPDATE
    // ------------------------------------------------

    private void broadcastScoreUpdate(
            String participantId,
            String questionId,
            int score,
            boolean correct,
            String causeEventId
    ) {

        ScoreUpdate update = new ScoreUpdate(
                participantId,
                questionId,
                score,
                correct
        );

        for (Map.Entry<String, QuizClientRemote> entry
                : participants.entrySet()) {

            String receiverId = entry.getKey();

            try {

                EventRecord sendEvent = eventLogger.logSend(
                        "Sending score update to " + receiverId,
                        Collections.singletonList(causeEventId)
                );

                entry.getValue().receiveScoreUpdate(
                        update,
                        sendEvent.getTimestamp(),
                        sendEvent.getEventId()
                );

                System.out.println(
                        "[SERVER] Score update sent to " + receiverId
                                + " | Timestamp: "
                                + sendEvent.getTimestamp()
                );

            } catch (RemoteException e) {

                System.out.println(
                        "[SERVER] Score update failed for " + receiverId
                );
            }
        }
    }

    // ------------------------------------------------
    // FINISH QUIZ AND DECLARE WINNER
    // ------------------------------------------------

    private void finishQuiz() {

        quizFinished = true;
        quizStarted = false;

        String result = generateFinalResult();

        EventRecord finishEvent = eventLogger.logInternal(
                "Quiz finished and winner determined",
                lastCauseEventId == null
                        ? Collections.<String>emptyList()
                        : Collections.singletonList(lastCauseEventId)
        );

        System.out.println("\n================================");
        System.out.println("          QUIZ FINISHED");
        System.out.println("================================");

        System.out.println(result);

        for (Map.Entry<String, QuizClientRemote> entry
                : participants.entrySet()) {

            try {

                EventRecord sendEvent = eventLogger.logSend(
                        "Sending final result to " + entry.getKey(),
                        Collections.singletonList(finishEvent.getEventId())
                );

                entry.getValue().quizFinished(
                        result,
                        sendEvent.getTimestamp(),
                        sendEvent.getEventId()
                );

            } catch (RemoteException e) {

                System.out.println(
                        "[SERVER] Could not send final result to "
                                + entry.getKey()
                );
            }
        }
    }

    // ------------------------------------------------
    // GENERATE FINAL SCOREBOARD
    // ------------------------------------------------

    private String generateFinalResult() {

        List<Map.Entry<String, Integer>> leaderboard =
                new ArrayList<>(scores.entrySet());

        leaderboard.sort(
                Comparator
                        .<Map.Entry<String, Integer>>comparingInt(
                                Map.Entry::getValue
                        )
                        .reversed()
                        .thenComparing(Map.Entry::getKey)
        );

        StringBuilder result = new StringBuilder();

        result.append("\nFINAL LEADERBOARD\n");

        int rank = 1;

        for (Map.Entry<String, Integer> entry : leaderboard) {

            result.append(rank++)
                    .append(". ")
                    .append(entry.getKey())
                    .append(" - ")
                    .append(entry.getValue())
                    .append(" points\n");
        }

        if (!leaderboard.isEmpty()) {

            int highestScore = leaderboard.get(0).getValue();

            List<String> winners = new ArrayList<>();

            for (Map.Entry<String, Integer> entry : leaderboard) {

                if (entry.getValue() == highestScore) {
                    winners.add(entry.getKey());
                } else {
                    break;
                }
            }

            if (winners.size() == 1) {
                result.append("\nWinner: ").append(winners.get(0));
            } else {
                result.append("\nJoint winners: ")
                        .append(String.join(", ", winners));
            }
        }

        return result.toString();
    }

    private int getScore(String participantId) {

        Integer score = scores.get(participantId);

        return score == null ? 0 : score;
    }
}