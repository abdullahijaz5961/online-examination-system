package com.exam.evaluation;

import com.exam.common.NamedThreadFactory;
import com.exam.examination.Exam;
import com.exam.examination.Question;
import com.exam.submission.Submission;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public final class AsyncEvaluationService implements AutoCloseable {

    private static final long SHUTDOWN_TIMEOUT_SECONDS = 10;

    private final AnswerEvaluator evaluator;
    private final ExecutorService evaluationPool;
    private final Semaphore evaluationSlots;

    public AsyncEvaluationService(AnswerEvaluator evaluator, int poolSize, int maxConcurrentEvaluations) {
        if (poolSize <= 0 || maxConcurrentEvaluations <= 0) {
            throw new IllegalArgumentException("Pool size and evaluation slots must be greater than zero.");
        }
        this.evaluator = evaluator;
        this.evaluationPool = Executors.newFixedThreadPool(poolSize, new NamedThreadFactory("evaluator"));
        this.evaluationSlots = new Semaphore(maxConcurrentEvaluations);
    }

    public CompletableFuture<Integer> evaluateAsync(Exam exam, Submission submission) {
        List<CompletableFuture<Integer>> questionScores = exam.getQuestions().stream()
                .map(question -> CompletableFuture.supplyAsync(
                        () -> evaluateWithLimit(question, submission.answerFor(question.getId())),
                        evaluationPool))
                .toList();
        return CompletableFuture.allOf(questionScores.toArray(new CompletableFuture<?>[0]))
                .thenApply(ignored -> questionScores.stream().mapToInt(CompletableFuture::join).sum());
    }

    private int evaluateWithLimit(Question question, String answer) {
        try {
            evaluationSlots.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CompletionException(e);
        }
        try {
            return evaluator.evaluate(question, answer);
        } finally {
            evaluationSlots.release();
        }
    }

    @Override
    public void close() {
        evaluationPool.shutdown();
        try {
            if (!evaluationPool.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                evaluationPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            evaluationPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
