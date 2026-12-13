package quiz.client;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import quiz.common.AnswerSubmission;
import quiz.common.LamportClock;
import quiz.common.RegistrationResult;
import quiz.common.SubmissionResult;
import quiz.remote.QuizRemote;

public class QuizClient {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 1099;
    private static final String SERVICE_NAME = "QuizService";

    private static final BlockingQueue<String> inputQueue =
            new LinkedBlockingQueue<>();

    private static final AtomicBoolean inputEnded =
            new AtomicBoolean(false);

    public static void main(String[] args) {

        QuizClientImpl callback = null;

        try {

            startInputThread();

            System.out.println("\n======================================");
            System.out.println("       DISTRIBUTED QUIZ CLIENT");
            System.out.println("======================================");

            System.out.print("Enter Participant ID: ");
            String participantId = readInput(null);

            if (participantId == null) {
                return;
            }

            participantId = participantId.trim();

            if (participantId.isEmpty()) {
                System.out.println("Participant ID cannot be empty.");
                return;
            }

            System.out.print("Enter Participant Name: ");
            String participantName = readInput(null);

            if (participantName == null) {
                return;
            }

            participantName = participantName.trim();

            if (participantName.isEmpty()) {
                System.out.println("Participant name cannot be empty.");
                return;
            }

            String processId = "CLIENT-" + participantId;

            LamportClock clock = new LamportClock();

            Registry registry = LocateRegistry.getRegistry(
                    SERVER_HOST,
                    SERVER_PORT
            );

            QuizRemote server = (QuizRemote) registry.lookup(
                    SERVICE_NAME
            );

            // Registration is a SEND event.
            long registrationTimestamp = clock.tick();

            String registrationEventId =
                    processId + "-" + UUID.randomUUID();

            callback = new QuizClientImpl(
                    participantId,
                    processId,
                    clock,
                    registrationEventId
            );

            System.out.println("\nConnecting to quiz server...");

            RegistrationResult registration =
                    server.registerParticipant(
                            participantId,
                            participantName,
                            callback,
                            registrationTimestamp,
                            registrationEventId
                    );

            if (!registration.isSuccessful()) {

                System.out.println(
                        "Registration failed: "
                        + registration.getMessage()
                );

                return;
            }

            System.out.println(
                    "\nRegistration successful!"
            );

            System.out.println(
                    "Participant ID: " + participantId
            );

            System.out.println(
                    "Logical Clock: " + clock.getTime()
            );

            System.out.println(
                    "\nWaiting for quiz questions..."
            );

            // Main quiz loop.
            while (!callback.isQuizEnded()) {

                System.out.println("\n========== QUIZ MENU ==========");
                System.out.println("1. Submit Answer");
                System.out.println("2. View Logical Clock");
                System.out.println("3. Exit");
                System.out.println("===============================");

                System.out.print("Enter your choice: ");

                String choice = readInput(callback);

                if (choice == null) {
                    break;
                }

                switch (choice.trim()) {

                    case "1":

                        if (callback.isQuizEnded()) {
                            break;
                        }

                        System.out.print("Enter Question ID: ");

                        String questionId = readInput(callback);

                        if (questionId == null) {
                            break;
                        }

                        questionId = questionId.trim();

                        System.out.print(
                                "Enter selected option number: "
                        );

                        String optionInput = readInput(callback);

                        if (optionInput == null) {
                            break;
                        }

                        int selectedOption;

                        try {

                            selectedOption = Integer.parseInt(
                                    optionInput.trim()
                            );

                        } catch (NumberFormatException e) {

                            System.out.println(
                                    "Invalid option. Enter a number."
                            );

                            break;
                        }

                        if (callback.isQuizEnded()) {
                            break;
                        }

                        // Create answer submission.
                        // This increments the client's Lamport clock.
                        AnswerSubmission submission =
                                callback.createAnswerSubmission(
                                        questionId,
                                        selectedOption
                                );

                        System.out.println(
                                "\nSubmitting answer..."
                        );

                        SubmissionResult result =
                                server.submitAnswer(submission);

                        System.out.println(
                                "\nSubmission Status: "
                                + result.isAccepted()
                        );

                        System.out.println(
                                "Message: "
                                + result.getMessage()
                        );

                        System.out.println(
                                "Updated Score: "
                                + result.getUpdatedScore()
                        );

                        System.out.println(
                                "Client Logical Clock: "
                                + clock.getTime()
                        );

                        break;

                    case "2":

                        System.out.println(
                                "\nCurrent Logical Clock: "
                                + clock.getTime()
                        );

                        break;

                    case "3":

                        System.out.println(
                                "\nExiting quiz client..."
                        );

                        return;

                    default:

                        System.out.println(
                                "Invalid choice. Try again."
                        );
                }
            }

            if (callback.isQuizEnded()) {

                System.out.println(
                        "\n======================================"
                );

                System.out.println(
                        "       QUIZ SESSION COMPLETED"
                );

                System.out.println(
                        "======================================"
                );

                System.out.println(
                        "Client is shutting down automatically."
                );
            }

        } catch (Exception e) {

            System.err.println(
                    "Client Error: " + e.getMessage()
            );

            e.printStackTrace();

        } finally {

            if (callback != null) {

                try {

                    UnicastRemoteObject.unexportObject(
                            callback,
                            true
                    );

                } catch (Exception e) {

                    System.err.println(
                            "Error closing client callback: "
                            + e.getMessage()
                    );
                }
            }

            System.out.println("Quiz client terminated.");
        }
    }

    /*
     * Reads console input without blocking the main quiz loop.
     * This allows the client to detect the quizFinished callback
     * even when the user is not entering anything.
     */
    private static String readInput(QuizClientImpl callback)
            throws InterruptedException {

        while (callback == null || !callback.isQuizEnded()) {

            String input = inputQueue.poll(
                    200,
                    TimeUnit.MILLISECONDS
            );

            if (input != null) {
                return input;
            }

            if (inputEnded.get()) {
                return null;
            }
        }

        return null;
    }

    /*
     * Dedicated daemon thread for reading console input.
     */
    private static void startInputThread() {

        Thread inputThread = new Thread(() -> {

            Scanner scanner = new Scanner(System.in);

            try {

                while (scanner.hasNextLine()) {

                    inputQueue.put(scanner.nextLine());
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } finally {

                inputEnded.set(true);
            }

        });

        inputThread.setDaemon(true);
        inputThread.setName("Quiz-Console-Input");

        inputThread.start();
    }
}