package com.exam.examination;

import com.exam.TestData;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExamTest {

    @Test
    void shouldCalculateTotalMarks() {
        assertEquals(10, TestData.exam().totalMarks());
    }

    @Test
    void shouldBeOpenExactlyAtStartTime() {
        assertTrue(TestData.exam().hasStartedAt(TestData.START));
    }

    @Test
    void shouldNotBeStartedBeforeStartTime() {
        assertFalse(TestData.exam().hasStartedAt(TestData.START.minusSeconds(1)));
    }

    @Test
    void shouldStillAcceptExactlyAtDeadline() {
        assertFalse(TestData.exam().isClosedAt(TestData.DEADLINE));
    }

    @Test
    void shouldBeClosedOneSecondAfterDeadline() {
        assertTrue(TestData.exam().isClosedAt(TestData.DEADLINE.plusSeconds(1)));
    }

    @Test
    void shouldRejectDeadlineBeforeStart() {
        List<Question> questions = TestData.exam().getQuestions();
        assertThrows(IllegalArgumentException.class, () -> new Exam("E2", "Invalid", questions,
                TestData.START, TestData.START.minus(Duration.ofMinutes(1))));
    }

    @Test
    void shouldRejectExamWithoutQuestions() {
        assertThrows(IllegalArgumentException.class,
                () -> new Exam("E2", "Empty", List.of(), TestData.START, TestData.DEADLINE));
    }

    @Test
    void shouldRejectQuestionWithZeroMarks() {
        assertThrows(IllegalArgumentException.class, () -> new Question("Q9", "Text", "Answer", 0));
    }

    @Test
    void shouldRejectDuplicateExamCreation() {
        ExamService examService = new ExamService();
        examService.createExam(TestData.exam());

        assertThrows(IllegalStateException.class, () -> examService.createExam(TestData.exam()));
    }
}
