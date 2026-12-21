package com.exam.examination;

public final class Question {

    private final String id;
    private final String text;
    private final String modelAnswer;
    private final int marks;

    public Question(String id, String text, String modelAnswer, int marks) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Question id is required.");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Question text is required.");
        }
        if (modelAnswer == null || modelAnswer.isBlank()) {
            throw new IllegalArgumentException("Model answer is required.");
        }
        if (marks <= 0) {
            throw new IllegalArgumentException("Marks must be greater than zero.");
        }
        this.id = id;
        this.text = text;
        this.modelAnswer = modelAnswer;
        this.marks = marks;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public String getModelAnswer() {
        return modelAnswer;
    }

    public int getMarks() {
        return marks;
    }
}
