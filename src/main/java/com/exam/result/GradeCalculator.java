package com.exam.result;

public final class GradeCalculator {

    private static final double MIN_PERCENTAGE = 0.0;
    private static final double MAX_PERCENTAGE = 100.0;
    private static final double GRADE_A_THRESHOLD = 85.0;
    private static final double GRADE_B_THRESHOLD = 70.0;
    private static final double GRADE_C_THRESHOLD = 55.0;
    private static final double GRADE_D_THRESHOLD = 50.0;

    public Grade gradeFor(double percentage) {
        validate(percentage);
        if (percentage >= GRADE_A_THRESHOLD) {
            return Grade.A;
        }
        if (percentage >= GRADE_B_THRESHOLD) {
            return Grade.B;
        }
        if (percentage >= GRADE_C_THRESHOLD) {
            return Grade.C;
        }
        if (percentage >= GRADE_D_THRESHOLD) {
            return Grade.D;
        }
        return Grade.F;
    }

    private void validate(double percentage) {
        if (percentage < MIN_PERCENTAGE || percentage > MAX_PERCENTAGE) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
    }
}
