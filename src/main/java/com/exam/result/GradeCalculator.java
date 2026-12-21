package com.exam.result;

public final class GradeCalculator {

    public Grade gradeFor(double percentage) {
        if (percentage >= 85) {
            return Grade.A;
        }
        if (percentage >= 70) {
            return Grade.B;
        }
        if (percentage >= 55) {
            return Grade.C;
        }
        if (percentage >= 50) {
            return Grade.D;
        }
        return Grade.F;
    }
}
