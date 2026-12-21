package com.exam.processing;

import com.exam.common.NamedThreadFactory;
import com.exam.evaluation.AsyncEvaluationService;
import com.exam.examination.Exam;
import com.exam.examination.ExamService;
import com.exam.result.ResultCalculator;
import com.exam.result.ResultService;
import com.exam.submission.Submission;
import com.exam.submission.SubmissionQueue;

import java.time.Duration;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class SubmissionProcessor {

    private static final Logger LOGGER = Logger.getLogger(SubmissionProcessor.class.getName());
    private static final Duration POLL_TIMEOUT = Duration.ofMillis(100);

    private final SubmissionQueue submissionQueue;
    private final ExamService examService;
    private final AsyncEvaluationService evaluationService;
    private final ResultCalculator resultCalculator;
    private final ResultService resultService;
    private final int consumerCount;
    private final ExecutorService consumers;
    private final Queue<CompletableFuture<Void>> pendingResults = new ConcurrentLinkedQueue<>();
    private final AtomicInteger processedCount = new AtomicInteger();
    private final AtomicInteger failedCount = new AtomicInteger();
    private volatile boolean running;

    public SubmissionProcessor(SubmissionQueue submissionQueue,
                               ExamService examService,
                               AsyncEvaluationService evaluationService,
                               ResultCalculator resultCalculator,
                               ResultService resultService,
                               int consumerCount) {
        if (consumerCount <= 0) {
            throw new IllegalArgumentException("Consumer count must be greater than zero.");
        }
        this.submissionQueue = submissionQueue;
        this.examService = examService;
        this.evaluationService = evaluationService;
        this.resultCalculator = resultCalculator;
        this.resultService = resultService;
        this.consumerCount = consumerCount;
        this.consumers = Executors.newFixedThreadPool(consumerCount, new NamedThreadFactory("processor"));
    }

    public synchronized void start() {
        if (running) {
            return;
        }
        running = true;
        for (int i = 0; i < consumerCount; i++) {
            consumers.execute(this::consumeSubmissions);
        }
    }

    private void consumeSubmissions() {
        try {
            while (running || !submissionQueue.isEmpty()) {
                submissionQueue.poll(POLL_TIMEOUT).ifPresent(this::process);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void process(Submission submission) {
        Exam exam = examService.getExam(submission.getExamId());
        String worker = Thread.currentThread().getName();
        LOGGER.info(() -> worker + " picked submission " + submission.key());
        CompletableFuture<Void> pipeline = evaluationService.evaluateAsync(exam, submission)
                .thenApply(score -> resultCalculator.calculate(
                        submission.getStudentId(), exam.getId(), score, exam.totalMarks()))
                .thenAccept(result -> {
                    resultService.recordResult(result);
                    processedCount.incrementAndGet();
                    LOGGER.info(() -> "Result ready: " + result);
                })
                .exceptionally(error -> {
                    failedCount.incrementAndGet();
                    LOGGER.log(Level.WARNING, "Evaluation failed for " + submission.key(), error);
                    return null;
                });
        pendingResults.add(pipeline);
    }

    public void shutdownAndAwait(Duration timeout) throws InterruptedException {
        running = false;
        consumers.shutdown();
        if (!consumers.awaitTermination(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
            consumers.shutdownNow();
        }
        try {
            CompletableFuture.allOf(pendingResults.toArray(new CompletableFuture<?>[0]))
                    .get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("Result processing did not complete in time.", e);
        }
    }

    public int getProcessedCount() {
        return processedCount.get();
    }

    public int getFailedCount() {
        return failedCount.get();
    }
}
