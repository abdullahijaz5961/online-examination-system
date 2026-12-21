package com.exam.submission;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public final class SubmissionQueue {

    private final BlockingQueue<Submission> queue;

    public SubmissionQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be greater than zero.");
        }
        this.queue = new LinkedBlockingQueue<>(capacity);
    }

    public void put(Submission submission) throws InterruptedException {
        queue.put(submission);
    }

    public Optional<Submission> poll(Duration timeout) throws InterruptedException {
        return Optional.ofNullable(queue.poll(timeout.toMillis(), TimeUnit.MILLISECONDS));
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
