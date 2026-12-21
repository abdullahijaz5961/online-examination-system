package com.exam.result;

public final class GradeCalculator {

    private static final double GRADE_A_THRESHOLD = 85.0;
    private static final double GRADE_B_THRESHOLD = 70.0;
    private static final double GRADE_C_THRESHOLD = 55.0;
    private static final double GRADE_D_THRESHOLD = 50.0;

    public Grade gradeFor(double percentage) {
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
}
