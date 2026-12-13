package quiz.common;

import java.io.Serializable;

public class RegistrationResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean successful;
    private String message;

    public RegistrationResult(boolean successful, String message) {
        this.successful = successful;
        this.message = message;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getMessage() {
        return message;
    }
}