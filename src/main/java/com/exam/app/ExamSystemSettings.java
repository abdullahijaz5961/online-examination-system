package com.exam.app;

public record ExamSystemSettings(int queueCapacity,
                                 int processorThreads,
                                 int evaluatorThreads,
                                 int maxConcurrentEvaluations) {

    private static final int DEFAULT_QUEUE_CAPACITY = 50;
    private static final int DEFAULT_PROCESSOR_THREADS = 3;
    private static final int DEFAULT_EVALUATOR_THREADS = 4;
    private static final int DEFAULT_MAX_CONCURRENT_EVALUATIONS = 4;

    public static ExamSystemSettings defaults() {
        return new ExamSystemSettings(DEFAULT_QUEUE_CAPACITY, DEFAULT_PROCESSOR_THREADS,
                DEFAULT_EVALUATOR_THREADS, DEFAULT_MAX_CONCURRENT_EVALUATIONS);
    }
}
