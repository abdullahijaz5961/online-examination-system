package com.exam.result;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GradeCalculatorTest {

    @Test
    void shouldAwardGradeAForNinetyPercent() {
        GradeCalculator calculator = new GradeCalculator();
        assertEquals(Grade.A, calculator.gradeFor(90));
    }
}
