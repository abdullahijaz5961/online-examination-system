package com.exam.evaluation;

import com.exam.examination.Question;

public interface AnswerEvaluator {

    int evaluate(Question question, String answer);
}
