package com.exam.examination;

import java.time.Instant;
import java.util.List;

public final class Exam {

    private final String id;
    private final String title;
    private final List<Question> questions;
    private final Instant startTime;
    private final Instant deadline;

    public Exam(String id, String title, List<Question> questions, Instant startTime, Instant deadline) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Exam id is required.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Exam title is required.");
        }
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("Exam must contain at least one question.");
        }
        if (startTime == null || deadline == null) {
            throw new IllegalArgumentException("Exam start time and deadline are required.");
        }
        if (!deadline.isAfter(startTime)) {
            throw new IllegalArgumentException("Exam deadline must be after the start time.");
        }
        this.id = id;
        this.title = title;
        this.questions = List.copyOf(questions);
        this.startTime = startTime;
        this.deadline = deadline;
    }

    public boolean hasStartedAt(Instant moment) {
        return !moment.isBefore(startTime);
    }

    public boolean isClosedAt(Instant moment) {
        return moment.isAfter(deadline);
    }

    public int totalMarks() {
        return questions.stream().mapToInt(Question::getMarks).sum();
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getDeadline() {
        return deadline;
    }
}
