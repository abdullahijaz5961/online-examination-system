package com.exam.submission;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DuplicateSubmissionGuardTest {

    @Test
    void shouldAcceptFirstRegistrationOnly() {
        DuplicateSubmissionGuard guard = new DuplicateSubmissionGuard();

        assertTrue(guard.tryRegister("EXAM-1:S01"));
        assertFalse(guard.tryRegister("EXAM-1:S01"));
    }

    @Test
    void shouldTreatDifferentExamsAsDifferentKeys() {
        DuplicateSubmissionGuard guard = new DuplicateSubmissionGuard();

        assertTrue(guard.tryRegister("EXAM-1:S01"));
        assertTrue(guard.tryRegister("EXAM-2:S01"));
    }

    @Test
    void shouldAllowRegistrationAgainAfterRelease() {
        DuplicateSubmissionGuard guard = new DuplicateSubmissionGuard();
        guard.tryRegister("EXAM-1:S01");

        guard.release("EXAM-1:S01");

        assertFalse(guard.isRegistered("EXAM-1:S01"));
        assertTrue(guard.tryRegister("EXAM-1:S01"));
    }

    @Test
    void shouldAllowOnlyOneConcurrentRegistrationForSameKey() throws Exception {
        DuplicateSubmissionGuard guard = new DuplicateSubmissionGuard();
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<Callable<Boolean>> attempts = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            attempts.add(() -> guard.tryRegister("EXAM-1:S01"));
        }
        int successes = 0;
        try {
            for (Future<Boolean> result : executor.invokeAll(attempts)) {
                if (Boolean.TRUE.equals(result.get())) {
                    successes++;
                }
            }
        } finally {
            executor.shutdown();
        }

        assertEquals(1, successes);
    }
}
