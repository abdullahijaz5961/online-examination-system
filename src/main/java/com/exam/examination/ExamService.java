package com.exam.examination;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class ExamService {

    private final Map<String, Exam> exams = new ConcurrentHashMap<>();

    public void createExam(Exam exam) {
        if (exam == null) {
            throw new IllegalArgumentException("Exam is required.");
        }
        if (exams.putIfAbsent(exam.getId(), exam) != null) {
            throw new IllegalStateException("Exam already exists: " + exam.getId());
        }
    }

    public Optional<Exam> findExam(String examId) {
        if (examId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(exams.get(examId));
    }

    public Exam getExam(String examId) {
        return findExam(examId)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found: " + examId));
    }
}
