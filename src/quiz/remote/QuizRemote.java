package quiz.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;

import quiz.common.AnswerSubmission;
import quiz.common.RegistrationResult;
import quiz.common.SubmissionResult;

public interface QuizRemote extends Remote {

    RegistrationResult registerParticipant(
        String participantId,
        String participantName,
        QuizClientRemote callback,
        long clientTimestamp,
        String clientEventId
    ) throws RemoteException;

    SubmissionResult submitAnswer(
        AnswerSubmission submission
    ) throws RemoteException;
}