package com.exam.app;

import com.exam.evaluation.AsyncEvaluationService;
import com.exam.evaluation.SimilarityAnswerEvaluator;
import com.exam.examination.Exam;
import com.exam.examination.ExamService;
import com.exam.processing.SubmissionProcessor;
import com.exam.result.GradeCalculator;
import com.exam.result.Result;
import com.exam.result.ResultCalculator;
import com.exam.result.ResultService;
import com.exam.student.Student;
import com.exam.student.StudentService;
import com.exam.submission.DuplicateSubmissionGuard;
import com.exam.submission.SubmissionQueue;
import com.exam.submission.SubmissionService;
import com.exam.submission.SubmissionStatus;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ExamSystem implements AutoCloseable {

    private static final Duration SHUTDOWN_TIMEOUT = Duration.ofSeconds(30);

    private final StudentService studentService = new StudentService();
    private final ExamService examService = new ExamService();
    private final ResultService resultService = new ResultService();
    private final SubmissionService submissionService;
    private final AsyncEvaluationService evaluationService;
    private final SubmissionProcessor submissionProcessor;
    private boolean closed;

    public ExamSystem(Clock clock, ExamSystemSettings settings) {
        SubmissionQueue submissionQueue = new SubmissionQueue(settings.queueCapacity());
        this.submissionService = new SubmissionService(studentService, examService,
                new DuplicateSubmissionGuard(), submissionQueue, clock);
        this.evaluationService = new AsyncEvaluationService(new SimilarityAnswerEvaluator(),
                settings.evaluatorThreads(), settings.maxConcurrentEvaluations());
        this.submissionProcessor = new SubmissionProcessor(submissionQueue, examService, evaluationService,
                new ResultCalculator(new GradeCalculator()), resultService, settings.processorThreads());
    }

    public void registerStudent(Student student) {
        studentService.registerStudent(student);
    }

    public void createExam(Exam exam) {
        examService.createExam(exam);
    }

    public void start() {
        submissionProcessor.start();
    }

    public SubmissionStatus submit(String studentId, String examId, Map<String, String> answers) {
        return submissionService.submit(studentId, examId, answers);
    }

    public Optional<Result> findResult(String studentId, String examId) {
        return resultService.findResult(studentId, examId);
    }

    public List<Result> getResults() {
        return resultService.getAllResults();
    }

    public int getFailedEvaluations() {
        return submissionProcessor.getFailedCount();
    }

    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            submissionProcessor.shutdownAndAwait(SHUTDOWN_TIMEOUT);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            evaluationService.close();
        }
    }
}
