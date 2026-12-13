package quiz.common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class QuizQuestion implements Serializable {

    private static final long serialVersionUID = 1L;

    private String questionId;
    private String questionText;
    private List<String> options;
    private int points;

    public QuizQuestion(String questionId, String questionText,
                        List<String> options, int points) {

        this.questionId = questionId;
        this.questionText = questionText;
        this.options = new ArrayList<>(options);
        this.points = points;
    }

    public String getQuestionId() {
        return questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public List<String> getOptions() {
        return new ArrayList<>(options);
    }

    public int getPoints() {
        return points;
    }
}