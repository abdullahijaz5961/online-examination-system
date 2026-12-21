package com.exam.evaluation;

import com.exam.TestData;
import com.exam.examination.Question;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SimilarityAnswerEvaluatorTest {

    private SimilarityAnswerEvaluator evaluator;
    private Question question;

    @BeforeEach
    void setUp() {
        evaluator = new SimilarityAnswerEvaluator();
        question = new Question("Q1", "What is a thread?", TestData.THREAD_ANSWER, 4);
    }

    @Test
    void shouldGiveFullMarksForExactAnswer() {
        assertEquals(4, evaluator.evaluate(question, TestData.THREAD_ANSWER));
    }

    @Test
    void shouldIgnoreCaseAndPunctuation() {
        assertEquals(4, evaluator.evaluate(question, "A THREAD is a lightweight unit of execution, within a process!"));
    }

    @Test
    void shouldGivePartialMarksForPartlyCorrectAnswer() {
        assertEquals(2, evaluator.evaluate(question, "thread is a lightweight unit of execution"));
    }

    @Test
    void shouldGiveZeroForWrongAnswer() {
        assertEquals(0, evaluator.evaluate(question, "a process has its own memory"));
    }

    @Test
    void shouldGiveZeroForBlankAnswer() {
        assertEquals(0, evaluator.evaluate(question, "   "));
    }

    @Test
    void shouldGiveZeroForMissingAnswer() {
        assertEquals(0, evaluator.evaluate(question, null));
    }
}
