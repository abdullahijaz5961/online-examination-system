package com.exam.submission;

import com.exam.examination.Exam;
import com.exam.examination.ExamService;
import com.exam.student.StudentService;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

public final class SubmissionService {

    private final StudentService studentService;
    private final ExamService examService;
    private final DuplicateSubmissionGuard duplicateGuard;
    private final SubmissionQueue submissionQueue;
    private final Clock clock;

    public SubmissionService(StudentService studentService,
                             ExamService examService,
                             DuplicateSubmissionGuard duplicateGuard,
                             SubmissionQueue submissionQueue,
                             Clock clock) {
        this.studentService = studentService;
        this.examService = examService;
        this.duplicateGuard = duplicateGuard;
        this.submissionQueue = submissionQueue;
        this.clock = clock;
    }

    public SubmissionStatus submit(String studentId, String examId, Map<String, String> answers) {
        Optional<Exam> exam = examService.findExam(examId);
        if (exam.isEmpty()) {
            return SubmissionStatus.UNKNOWN_EXAM;
        }
        if (!studentService.isRegistered(studentId)) {
            return SubmissionStatus.UNKNOWN_STUDENT;
        }
        Instant now = clock.instant();
        if (!exam.get().hasStartedAt(now)) {
            return SubmissionStatus.EXAM_NOT_STARTED;
        }
        if (exam.get().isClosedAt(now)) {
            return SubmissionStatus.DEADLINE_PASSED;
        }
        Submission submission = new Submission(studentId, examId, answers, now);
        if (!duplicateGuard.tryRegister(submission.key())) {
            return SubmissionStatus.DUPLICATE;
        }
        enqueue(submission);
        return SubmissionStatus.ACCEPTED;
    }

    private void enqueue(Submission submission) {
        try {
            submissionQueue.put(submission);
        } catch (InterruptedException e) {
            duplicateGuard.release(submission.key());
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Submission was interrupted: " + submission.key(), e);
        }
    }
}
