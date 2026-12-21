package com.exam.result;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GradeCalculatorTest {

    private GradeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new GradeCalculator();
    }

    @Test
    void shouldAwardGradeAForNinetyPercent() {
        assertEquals(Grade.A, calculator.gradeFor(90));
    }

    @Test
    void shouldAwardGradeAAtEightyFiveBoundary() {
        assertEquals(Grade.A, calculator.gradeFor(85));
    }

    @Test
    void shouldAwardGradeBJustBelowEightyFive() {
        assertEquals(Grade.B, calculator.gradeFor(84.99));
    }

    @Test
    void shouldAwardGradeBAtSeventyBoundary() {
        assertEquals(Grade.B, calculator.gradeFor(70));
    }

    @Test
    void shouldAwardGradeCJustBelowSeventy() {
        assertEquals(Grade.C, calculator.gradeFor(69.99));
    }

    @Test
    void shouldAwardGradeCAtFiftyFiveBoundary() {
        assertEquals(Grade.C, calculator.gradeFor(55));
    }

    @Test
    void shouldAwardGradeDAtFiftyBoundary() {
        assertEquals(Grade.D, calculator.gradeFor(50));
    }

    @Test
    void shouldAwardGradeFJustBelowFifty() {
        assertEquals(Grade.F, calculator.gradeFor(49.99));
    }

    @Test
    void shouldAwardGradeFForZero() {
        assertEquals(Grade.F, calculator.gradeFor(0));
    }

    @Test
    void shouldAwardGradeAForFullMarks() {
        assertEquals(Grade.A, calculator.gradeFor(100));
    }

    @Test
    void shouldRejectNegativePercentage() {
        assertThrows(IllegalArgumentException.class, () -> calculator.gradeFor(-0.01));
    }

    @Test
    void shouldRejectPercentageAboveHundred() {
        assertThrows(IllegalArgumentException.class, () -> calculator.gradeFor(100.01));
    }
}
