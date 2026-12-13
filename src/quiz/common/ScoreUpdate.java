package quiz.common;

import java.io.Serializable;

public class ScoreUpdate implements Serializable {

    private static final long serialVersionUID = 1L;

    private String participantId;
    private String questionId;
    private int score;
    private boolean correct;

    public ScoreUpdate(String participantId, String questionId,
                       int score, boolean correct) {

        this.participantId = participantId;
        this.questionId = questionId;
        this.score = score;
        this.correct = correct;
    }

    public String getParticipantId() {
        return participantId;
    }

    public String getQuestionId() {
        return questionId;
    }

    public int getScore() {
        return score;
    }

    public boolean isCorrect() {
        return correct;
    }
}