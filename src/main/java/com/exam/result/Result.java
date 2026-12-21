package com.exam.result;

public final class Result {

    private final String studentId;
    private final String examId;
    private final int obtainedMarks;
    private final int totalMarks;
    private final double percentage;
    private final Grade grade;

    public Result(String studentId, String examId, int obtainedMarks, int totalMarks,
                  double percentage, Grade grade) {
        this.studentId = studentId;
        this.examId = examId;
        this.obtainedMarks = obtainedMarks;
        this.totalMarks = totalMarks;
        this.percentage = percentage;
        this.grade = grade;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getExamId() {
        return examId;
    }

    public int getObtainedMarks() {
        return obtainedMarks;
    }

    public int getTotalMarks() {
        return totalMarks;
    }

    public double getPercentage() {
        return percentage;
    }

    public Grade getGrade() {
        return grade;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %d/%d | %.2f%% | %s",
                studentId, examId, obtainedMarks, totalMarks, percentage, grade);
    }
}
