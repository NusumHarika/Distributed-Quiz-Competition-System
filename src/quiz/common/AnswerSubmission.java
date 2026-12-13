package quiz.common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class AnswerSubmission implements Serializable {

    private static final long serialVersionUID = 1L;

    private String participantId;
    private String processId;
    private String questionId;
    private int selectedOption;

    private long senderTimestamp;
    private String senderEventId;
    private List<String> causalParentIds;

    public AnswerSubmission(String participantId, String processId,
                            String questionId, int selectedOption,
                            long senderTimestamp, String senderEventId,
                            List<String> causalParentIds) {

        this.participantId = participantId;
        this.processId = processId;
        this.questionId = questionId;
        this.selectedOption = selectedOption;
        this.senderTimestamp = senderTimestamp;
        this.senderEventId = senderEventId;

        this.causalParentIds = causalParentIds == null
                ? new ArrayList<>()
                : new ArrayList<>(causalParentIds);
    }

    public String getParticipantId() {
        return participantId;
    }

    public String getProcessId() {
        return processId;
    }

    public String getQuestionId() {
        return questionId;
    }

    public int getSelectedOption() {
        return selectedOption;
    }

    public long getSenderTimestamp() {
        return senderTimestamp;
    }

    public String getSenderEventId() {
        return senderEventId;
    }

    public List<String> getCausalParentIds() {
        return new ArrayList<>(causalParentIds);
    }
}