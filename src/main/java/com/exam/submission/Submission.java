package com.exam.submission;

import java.time.Instant;
import java.util.Map;

public final class Submission {

    private final String studentId;
    private final String examId;
    private final Map<String, String> answers;
    private final Instant submittedAt;

    public Submission(String studentId, String examId, Map<String, String> answers, Instant submittedAt) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student id is required.");
        }
        if (examId == null || examId.isBlank()) {
            throw new IllegalArgumentException("Exam id is required.");
        }
        if (answers == null) {
            throw new IllegalArgumentException("Answers are required.");
        }
        if (submittedAt == null) {
            throw new IllegalArgumentException("Submission time is required.");
        }
        this.studentId = studentId;
        this.examId = examId;
        this.answers = Map.copyOf(answers);
        this.submittedAt = submittedAt;
    }

    public static String keyOf(String studentId, String examId) {
        return examId + ":" + studentId;
    }

    public String key() {
        return keyOf(studentId, examId);
    }

    public String answerFor(String questionId) {
        return answers.getOrDefault(questionId, "");
    }

    public String getStudentId() {
        return studentId;
    }

    public String getExamId() {
        return examId;
    }

    public Map<String, String> getAnswers() {
        return answers;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }
}
