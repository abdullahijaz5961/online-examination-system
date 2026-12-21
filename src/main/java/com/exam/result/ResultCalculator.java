package com.exam.result;

public final class ResultCalculator {

    private static final double PERCENT = 100.0;
    private static final double ROUNDING_FACTOR = 100.0;

    private final GradeCalculator gradeCalculator;

    public ResultCalculator(GradeCalculator gradeCalculator) {
        this.gradeCalculator = gradeCalculator;
    }

    public Result calculate(String studentId, String examId, int obtainedMarks, int totalMarks) {
        if (totalMarks <= 0) {
            throw new IllegalArgumentException("Total marks must be greater than zero.");
        }
        if (obtainedMarks < 0 || obtainedMarks > totalMarks) {
            throw new IllegalArgumentException("Obtained marks must be between 0 and total marks.");
        }
        double percentage = roundToTwoDecimals(obtainedMarks * PERCENT / totalMarks);
        Grade grade = gradeCalculator.gradeFor(percentage);
        return new Result(studentId, examId, obtainedMarks, totalMarks, percentage, grade);
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * ROUNDING_FACTOR) / ROUNDING_FACTOR;
    }
}
