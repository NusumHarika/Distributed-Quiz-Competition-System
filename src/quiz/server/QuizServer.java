package quiz.server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import java.util.*;

import quiz.common.*;
import quiz.remote.*;

public class QuizServer {

    public static void main(String[] args) {

        if (args.length != 3) {
            System.out.println(
                "Usage: java quiz.server.QuizServer "
                + "<serverIP> <port> <expectedParticipants>"
            );
            return;
        }

        try {

            String serverIP = args[0].trim();
            int port = Integer.parseInt(args[1]);
            int expectedParticipants = Integer.parseInt(args[2]);

            // Validate server configuration
            if (serverIP.isEmpty()) {
                System.out.println("Server IP cannot be empty.");
                return;
            }

            if (port < 1 || port > 65535) {
                System.out.println("Port must be between 1 and 65535.");
                return;
            }

            if (expectedParticipants <= 0) {
                System.out.println(
                    "Expected participants must be greater than zero."
                );
                return;
            }

            // Set the IP address advertised by the RMI server
            System.setProperty(
                "java.rmi.server.hostname",
                serverIP
            );

            // Create the server's Lamport event logger
            EventLogger logger = new EventLogger("P0");

            // Prepare quiz questions and answer key
            List<QuizQuestion> questions = createQuestions();
            Map<String, Integer> answerKey = createAnswerKey();

            // Create the quiz coordinator
            QuizCoordinator coordinator = new QuizCoordinator(
                expectedParticipants,
                questions,
                answerKey,
                logger
            );

            // Start the RMI registry
            Registry registry = LocateRegistry.createRegistry(port);

            // Register the remote quiz service
            registry.rebind("QuizService", coordinator);

            System.out.println("\n================================");
            System.out.println("      DISTRIBUTED QUIZ SERVER");
            System.out.println("================================");

            System.out.println("Server IP: " + serverIP);
            System.out.println("RMI Port: " + port);
            System.out.println(
                "Expected participants: " + expectedParticipants
            );

            System.out.println("\nServer is ready.");
            System.out.println("Waiting for participants...");

        } catch (NumberFormatException e) {

            System.out.println(
                "Invalid input. Port and expected participants "
                + "must be integers."
            );

        } catch (Exception e) {

            System.out.println(
                "Server startup failed: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    private static List<QuizQuestion> createQuestions() {

        List<QuizQuestion> questions = new ArrayList<>();

        questions.add(
            new QuizQuestion(
                "Q1",
                "Which protocol is used for reliable data transmission?",
                Arrays.asList("HTTP", "TCP", "UDP", "IP"),
                10
            )
        );

        questions.add(
            new QuizQuestion(
                "Q2",
                "Which Java feature supports remote method invocation?",
                Arrays.asList("JDBC", "Java RMI", "JSP", "Servlet"),
                10
            )
        );

        questions.add(
            new QuizQuestion(
                "Q3",
                "Which algorithm is used to maintain logical event ordering?",
                Arrays.asList(
                    "Dijkstra",
                    "Lamport Clock",
                    "Prim",
                    "Binary Search"
                ),
                10
            )
        );

        return questions;
    }

    private static Map<String, Integer> createAnswerKey() {

        Map<String, Integer> answerKey = new HashMap<>();

        // Correct answers use 1-based option numbering.
        answerKey.put("Q1", 2);
        answerKey.put("Q2", 2);
        answerKey.put("Q3", 2);

        return answerKey;
    }
}