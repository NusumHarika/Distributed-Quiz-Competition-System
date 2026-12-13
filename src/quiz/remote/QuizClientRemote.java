package quiz.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;
import quiz.common.QuizQuestion;
import quiz.common.ScoreUpdate;

public interface QuizClientRemote extends Remote {

    void receiveQuestion(
        QuizQuestion question,
        long serverTimestamp,
        String serverEventId
    ) throws RemoteException;

    void receiveScoreUpdate(
        ScoreUpdate update,
        long serverTimestamp,
        String serverEventId
    ) throws RemoteException;

    void quizFinished(
        String result,
        long serverTimestamp,
        String serverEventId
    ) throws RemoteException;
}