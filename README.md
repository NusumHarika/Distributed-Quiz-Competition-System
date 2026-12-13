\# Distributed Quiz Competition System



A distributed multiplayer quiz application built using Java RMI, featuring Lamport Logical Clocks, distributed event logging, and concurrent client-server communication.



\## Overview



The Distributed Quiz Competition System allows multiple participants to join a centralized quiz server, answer questions, receive score updates, and compete for the highest score.



The application uses Java Remote Method Invocation (RMI) to enable communication between distributed clients and the quiz server.



Lamport Logical Clocks are implemented to track logical time and study event ordering across distributed processes.



\## Key Features



\- \*\*Distributed Client-Server Architecture:\*\* Multiple clients communicate with a centralized quiz server using Java RMI.

\- \*\*Lamport Logical Clocks:\*\* Tracks logical timestamps across distributed processes.

\- \*\*Event Logging:\*\* Records internal, send, and receive events with unique event IDs and causal parent references.

\- \*\*Concurrent Submissions:\*\* Synchronizes answer processing to protect shared quiz state.

\- \*\*Automatic Question Progression:\*\* Advances to the next question after all registered participants submit their answers.

\- \*\*Real-Time Score Updates:\*\* Broadcasts score updates to connected participants.

\- \*\*Duplicate Submission Prevention:\*\* Rejects multiple submissions for the same question from a participant.

\- \*\*Final Leaderboard:\*\* Calculates participant rankings and identifies the winner or joint winners.



\## Architecture



The application follows a distributed client-server architecture.



```text

&#x20;             +----------------------+

&#x20;             |     Quiz Server      |

&#x20;             |                      |

&#x20;             |  Quiz Coordinator    |

&#x20;             |  Lamport Event Log   |

&#x20;             |  Score Management    |

&#x20;             +----------+-----------+

&#x20;                        |

&#x20;                   Java RMI

&#x20;                        |

&#x20;         +--------------+--------------+

&#x20;         |              |              |

&#x20;    +----+----+    +----+----+    +----+----+

&#x20;    | Client 1|    | Client 2|    | Client N|

&#x20;    |         |    |         |    |         |

&#x20;    | Lamport |    | Lamport |    | Lamport |

&#x20;    | Clock   |    | Clock   |    | Clock   |

&#x20;    +---------+    +---------+    +---------+

```



\### Main Components



| Component | Responsibility |

|---|---|

| QuizServer | Initializes the RMI registry and publishes the quiz service |

| QuizCoordinator | Manages participants, questions, submissions, and scores |

| QuizClient | Handles participant interaction and server communication |

| QuizClientImpl | Implements remote callbacks from the server |

| LamportClock | Maintains logical timestamps |

| EventLogger | Records distributed events |

| EventRecord | Represents an individual logged event |

| QuizRemote | Defines server-side remote methods |

| QuizClientRemote | Defines client callback methods |



\## Technology Stack



\- \*\*Language:\*\* Java

\- \*\*Communication:\*\* Java RMI

\- \*\*Distributed Systems Concept:\*\* Lamport Logical Clocks

\- \*\*Concurrency:\*\* Java synchronization and multithreading

\- \*\*Data Structures:\*\* Java Collections Framework

\- \*\*Build:\*\* Java Compiler (javac)



\## Project Structure



```text

Distributed-Quiz-Competition-System/

│

├── src/

│   └── quiz/

│       ├── client/

│       │   ├── QuizClient.java

│       │   └── QuizClientImpl.java

│       │

│       ├── server/

│       │   ├── QuizServer.java

│       │   └── QuizCoordinator.java

│       │

│       ├── common/

│       │   ├── AnswerSubmission.java

│       │   ├── ClockTest.java

│       │   ├── EventLogger.java

│       │   ├── EventRecord.java

│       │   ├── LamportClock.java

│       │   ├── QuizQuestion.java

│       │   ├── RegistrationResult.java

│       │   ├── ScoreUpdate.java

│       │   └── SubmissionResult.java

│       │

│       └── remote/

│           ├── QuizClientRemote.java

│           └── QuizRemote.java

│

├── .gitignore

└── README.md

```



\## Getting Started



\### Prerequisites



\- Java Development Kit (JDK)

\- Git

\- A terminal or command prompt



\### 1. Clone the Repository



```bash

git clone https://github.com/NusumHarika/Distributed-Quiz-Competition-System.git

cd Distributed-Quiz-Competition-System

```



\### 2. Compile the Project



\*\*Windows PowerShell:\*\*



```powershell

New-Item -ItemType Directory -Force -Path out



javac -d out (Get-ChildItem -Recurse src -Filter \*.java | ForEach-Object { $\_.FullName })

```



\### 3. Start the Quiz Server



Open a terminal on the server machine.



```powershell

java -cp out quiz.server.QuizServer <serverIP> <port> <expectedParticipants>

```



Example:



```powershell

java -cp out quiz.server.QuizServer 127.0.0.1 1099 2

```



The server initializes the RMI registry and waits for the expected number of participants.



\### 4. Start Quiz Clients



Open separate terminals for each participant.



```powershell

java -cp out quiz.client.QuizClient <serverIP> <port>

```



For a local server:



```powershell

java -cp out quiz.client.QuizClient 127.0.0.1 1099

```



If no arguments are supplied, the client uses `localhost` and port `1099`.



For clients running on different machines, replace `127.0.0.1` with the server's reachable LAN IP address.



Ensure the required RMI ports are accessible through the machines' firewalls.



\## Lamport Logical Clocks



Each distributed process maintains its own logical clock.



The application follows the Lamport clock rules:



1\. \*\*Internal Event:\*\* Increment the local logical clock.

2\. \*\*Send Event:\*\* Increment the clock before sending a message.

3\. \*\*Receive Event:\*\* Update the clock using the maximum of the local timestamp and received timestamp, then increment it.



The event logger records:



\- Process ID

\- Event description

\- Logical timestamp

\- Event type

\- Unique event ID

\- Causal parent event IDs



These records help analyze event ordering and causal relationships across distributed processes.



\## Learning Outcomes



This project demonstrates practical implementation of:



\- Distributed client-server communication

\- Java Remote Method Invocation

\- Logical clock synchronization

\- Event ordering and causality

\- Concurrent request handling

\- Remote callbacks

\- Distributed event logging



\## Future Improvements



\- Add automated unit and integration tests.

\- Introduce a graphical user interface.

\- Persist participant scores and quiz history.

\- Add configurable quiz questions.

\- Improve automated distributed concurrency testing.



\## Author



Developed as a Distributed Computing project using Java RMI and Lamport Logical Clocks.

