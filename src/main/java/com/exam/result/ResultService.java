package com.exam.result;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class ResultService {

    private final Map<String, Result> results = new ConcurrentHashMap<>();

    public void recordResult(Result result) {
        String key = keyOf(result.getStudentId(), result.getExamId());
        if (results.putIfAbsent(key, result) != null) {
            throw new IllegalStateException("Result already recorded: " + key);
        }
    }

    public Optional<Result> findResult(String studentId, String examId) {
        return Optional.ofNullable(results.get(keyOf(studentId, examId)));
    }

    public List<Result> getAllResults() {
        return results.values().stream()
                .sorted(Comparator.comparing(Result::getExamId).thenComparing(Result::getStudentId))
                .toList();
    }

    public int resultCount() {
        return results.size();
    }

    private static String keyOf(String studentId, String examId) {
        return examId + ":" + studentId;
    }
}
