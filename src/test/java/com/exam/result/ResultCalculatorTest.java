package com.exam.result;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResultCalculatorTest {

    private ResultCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ResultCalculator(new GradeCalculator());
    }

    @Test
    void shouldCalculatePercentageAndGrade() {
        Result result = calculator.calculate("S01", "EXAM-1", 8, 10);

        assertEquals("S01", result.getStudentId());
        assertEquals("EXAM-1", result.getExamId());
        assertEquals(8, result.getObtainedMarks());
        assertEquals(10, result.getTotalMarks());
        assertEquals(80.0, result.getPercentage(), 0.001);
        assertEquals(Grade.B, result.getGrade());
    }

    @Test
    void shouldRoundPercentageToTwoDecimals() {
        Result result = calculator.calculate("S01", "EXAM-1", 2, 3);

        assertEquals(66.67, result.getPercentage(), 0.001);
        assertEquals(Grade.C, result.getGrade());
    }

    @Test
    void shouldGiveGradeAForFullMarks() {
        Result result = calculator.calculate("S01", "EXAM-1", 10, 10);

        assertEquals(100.0, result.getPercentage(), 0.001);
        assertEquals(Grade.A, result.getGrade());
    }

    @Test
    void shouldGiveGradeFForZeroMarks() {
        Result result = calculator.calculate("S01", "EXAM-1", 0, 10);

        assertEquals(0.0, result.getPercentage(), 0.001);
        assertEquals(Grade.F, result.getGrade());
    }

    @Test
    void shouldRejectZeroTotalMarks() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("S01", "EXAM-1", 0, 0));
    }

    @Test
    void shouldRejectObtainedMarksAboveTotal() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("S01", "EXAM-1", 11, 10));
    }

    @Test
    void shouldRejectNegativeObtainedMarks() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("S01", "EXAM-1", -1, 10));
    }
}
