package com.exam.result;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultServiceTest {

    private ResultService resultService;

    @BeforeEach
    void setUp() {
        resultService = new ResultService();
    }

    @Test
    void shouldStoreAndFindResult() {
        resultService.recordResult(new Result("S01", "EXAM-1", 9, 10, 90.0, Grade.A));

        assertTrue(resultService.findResult("S01", "EXAM-1").isPresent());
        assertEquals(1, resultService.resultCount());
    }

    @Test
    void shouldReturnEmptyForMissingResult() {
        assertFalse(resultService.findResult("S99", "EXAM-1").isPresent());
    }

    @Test
    void shouldRejectSecondResultForSameStudentAndExam() {
        resultService.recordResult(new Result("S01", "EXAM-1", 9, 10, 90.0, Grade.A));

        assertThrows(IllegalStateException.class,
                () -> resultService.recordResult(new Result("S01", "EXAM-1", 5, 10, 50.0, Grade.D)));
    }
}
