package quiz.common;

import java.io.Serializable;

public class SubmissionResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean accepted;
    private String message;
    private int updatedScore;

    public SubmissionResult(boolean accepted, String message,
                             int updatedScore) {

        this.accepted = accepted;
        this.message = message;
        this.updatedScore = updatedScore;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public String getMessage() {
        return message;
    }

    public int getUpdatedScore() {
        return updatedScore;
    }
}