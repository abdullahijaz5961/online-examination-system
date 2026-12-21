package com.exam;

import com.exam.examination.Exam;
import com.exam.examination.Question;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class TestData {

    public static final String EXAM_ID = "EXAM-1";
    public static final Instant START = Instant.parse("2026-12-21T09:00:00Z");
    public static final Instant DEADLINE = Instant.parse("2026-12-21T11:00:00Z");
    public static final String THREAD_ANSWER = "A thread is a lightweight unit of execution within a process";
    public static final String SEMAPHORE_ANSWER =
            "A semaphore limits how many threads can access a resource at the same time";

    private TestData() {
    }

    public static Exam exam() {
        return new Exam(EXAM_ID, "Concurrency Exam", List.of(
                new Question("Q1", "What is a thread?", THREAD_ANSWER, 4),
                new Question("Q2", "What does a semaphore do?", SEMAPHORE_ANSWER, 6)),
                START, DEADLINE);
    }

    public static Map<String, String> correctAnswers() {
        return Map.of("Q1", THREAD_ANSWER, "Q2", SEMAPHORE_ANSWER);
    }

    public static Map<String, String> wrongAnswers() {
        return Map.of("Q1", "a process has its own memory", "Q2", "it sorts numbers");
    }
}
