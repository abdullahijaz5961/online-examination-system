package com.exam.evaluation;

import com.exam.TestData;
import com.exam.submission.Submission;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AsyncEvaluationServiceTest {

    private AsyncEvaluationService evaluationService;

    @BeforeEach
    void setUp() {
        evaluationService = new AsyncEvaluationService(new SimilarityAnswerEvaluator(), 4, 2);
    }

    @AfterEach
    void tearDown() {
        evaluationService.close();
    }

    @Test
    void shouldEvaluateCorrectSubmissionAsynchronously() throws Exception {
        Submission submission = new Submission("S01", TestData.EXAM_ID, TestData.correctAnswers(), TestData.START);

        CompletableFuture<Integer> score = evaluationService.evaluateAsync(TestData.exam(), submission);

        assertEquals(10, score.get(5, TimeUnit.SECONDS).intValue());
    }

    @Test
    void shouldScoreZeroForWrongSubmission() throws Exception {
        Submission submission = new Submission("S01", TestData.EXAM_ID, TestData.wrongAnswers(), TestData.START);

        assertEquals(0, evaluationService.evaluateAsync(TestData.exam(), submission).get(5, TimeUnit.SECONDS).intValue());
    }

    @Test
    void shouldScoreMissingAnswersAsZero() throws Exception {
        Submission submission = new Submission("S01", TestData.EXAM_ID,
                Map.of("Q1", TestData.THREAD_ANSWER), TestData.START);

        assertEquals(4, evaluationService.evaluateAsync(TestData.exam(), submission).get(5, TimeUnit.SECONDS).intValue());
    }

    @Test
    void shouldNeverExceedConfiguredEvaluationSlots() throws Exception {
        AtomicInteger active = new AtomicInteger();
        AtomicInteger maxActive = new AtomicInteger();
        AnswerEvaluator slowEvaluator = (question, answer) -> {
            int current = active.incrementAndGet();
            maxActive.accumulateAndGet(current, Math::max);
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            active.decrementAndGet();
            return 1;
        };
        try (AsyncEvaluationService limited = new AsyncEvaluationService(slowEvaluator, 8, 2)) {
            CompletableFuture<?>[] futures = new CompletableFuture<?>[5];
            for (int i = 0; i < futures.length; i++) {
                Submission submission = new Submission("S" + i, TestData.EXAM_ID,
                        TestData.correctAnswers(), TestData.START);
                futures[i] = limited.evaluateAsync(TestData.exam(), submission);
            }
            CompletableFuture.allOf(futures).get(10, TimeUnit.SECONDS);
        }

        assertTrue(maxActive.get() <= 2);
    }
}
