package com.edugraph.model;

/**
 * Represents a single MCQ in the assessment module.
 */
public class Question {

    private String questionText;
    private String[] options;       // exactly 4 options (A-D)
    private int     correctOption;  // 0-based index of the correct answer

    public Question(String questionText, String[] options, int correctOption) {
        this.questionText  = questionText;
        this.options       = options;
        this.correctOption = correctOption;
    }

    public String   getQuestionText()  { return questionText; }
    public String[] getOptions()       { return options; }
    public int      getCorrectOption() { return correctOption; }
}
