package com.exam.evaluation;

import com.exam.examination.Question;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class SimilarityAnswerEvaluator implements AnswerEvaluator {

    private static final double FULL_CREDIT_SIMILARITY = 0.8;
    private static final double PARTIAL_CREDIT_SIMILARITY = 0.5;

    @Override
    public int evaluate(Question question, String answer) {
        if (answer == null || answer.isBlank()) {
            return 0;
        }
        double similarity = similarity(tokenize(question.getModelAnswer()), tokenize(answer));
        if (similarity >= FULL_CREDIT_SIMILARITY) {
            return question.getMarks();
        }
        if (similarity >= PARTIAL_CREDIT_SIMILARITY) {
            return question.getMarks() / 2;
        }
        return 0;
    }

    double similarity(Set<String> expected, Set<String> actual) {
        Set<String> union = new HashSet<>(expected);
        union.addAll(actual);
        if (union.isEmpty()) {
            return 0.0;
        }
        Set<String> intersection = new HashSet<>(expected);
        intersection.retainAll(actual);
        return (double) intersection.size() / union.size();
    }

    Set<String> tokenize(String text) {
        String normalized = text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", " ").trim();
        return Arrays.stream(normalized.split("\\s+"))
                .filter(token -> !token.isEmpty())
                .collect(Collectors.toSet());
    }
}
