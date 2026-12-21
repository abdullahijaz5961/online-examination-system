package com.exam.app;

import com.exam.common.NamedThreadFactory;
import com.exam.examination.Exam;
import com.exam.examination.Question;
import com.exam.result.Result;
import com.exam.student.Student;
import com.exam.submission.SubmissionStatus;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class Main {

    private static final String OPEN_EXAM_ID = "SE423-FINAL";
    private static final String CLOSED_EXAM_ID = "SE423-QUIZ";
    private static final int STUDENT_COUNT = 30;
    private static final int SUBMITTER_THREADS = 8;
    private static final int DUPLICATE_EVERY = 5;
    private static final int LATE_SUBMISSIONS = 3;
    private static final int ANSWER_PROFILES = 3;

    private static final String THREAD_ANSWER = "A thread is a lightweight unit of execution within a process";
    private static final String SEMAPHORE_ANSWER =
            "A semaphore limits how many threads can access a resource at the same time";
    private static final String RACE_ANSWER =
            "A race condition occurs when threads modify shared data concurrently and the result depends on execution order";

    private Main() {
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%5$s%n");
        Instant now = Instant.now();
        ExamSystem system = new ExamSystem(Clock.systemUTC(), ExamSystemSettings.defaults());
        Map<SubmissionStatus, Integer> statusCounts;
        try {
            system.createExam(createExam(OPEN_EXAM_ID, now.minus(Duration.ofMinutes(5)), now.plus(Duration.ofHours(1))));
            system.createExam(createExam(CLOSED_EXAM_ID, now.minus(Duration.ofHours(2)), now.minus(Duration.ofHours(1))));
            registerStudents(system);
            system.start();
            statusCounts = submitConcurrently(system);
        } finally {
            system.close();
        }
        printSummary(statusCounts, system.getResults(), system.getFailedEvaluations());
    }

    private static Exam createExam(String examId, Instant start, Instant deadline) {
        List<Question> questions = List.of(
                new Question("Q1", "What is a thread?", THREAD_ANSWER, 4),
                new Question("Q2", "What does a semaphore do?", SEMAPHORE_ANSWER, 4),
                new Question("Q3", "What is a race condition?", RACE_ANSWER, 2));
        return new Exam(examId, "Software Construction " + examId, questions, start, deadline);
    }

    private static void registerStudents(ExamSystem system) {
        for (int i = 1; i <= STUDENT_COUNT; i++) {
            system.registerStudent(new Student(studentId(i), "Student " + i));
        }
    }

    private static Map<SubmissionStatus, Integer> submitConcurrently(ExamSystem system)
            throws InterruptedException, ExecutionException {
        ExecutorService submitters = Executors.newFixedThreadPool(SUBMITTER_THREADS, new NamedThreadFactory("student"));
        try {
            List<Future<SubmissionStatus>> futures = submitters.invokeAll(buildSubmissionTasks(system));
            Map<SubmissionStatus, Integer> counts = new EnumMap<>(SubmissionStatus.class);
            for (Future<SubmissionStatus> future : futures) {
                counts.merge(future.get(), 1, Integer::sum);
            }
            return counts;
        } finally {
            submitters.shutdown();
        }
    }

    private static List<Callable<SubmissionStatus>> buildSubmissionTasks(ExamSystem system) {
        List<Callable<SubmissionStatus>> tasks = new ArrayList<>();
        for (int i = 1; i <= STUDENT_COUNT; i++) {
            String studentId = studentId(i);
            Map<String, String> answers = answersFor(i);
            tasks.add(submissionTask(system, studentId, OPEN_EXAM_ID, answers));
            if (i % DUPLICATE_EVERY == 0) {
                tasks.add(submissionTask(system, studentId, OPEN_EXAM_ID, answers));
            }
            if (i <= LATE_SUBMISSIONS) {
                tasks.add(submissionTask(system, studentId, CLOSED_EXAM_ID, answers));
            }
        }
        tasks.add(submissionTask(system, "UNKNOWN-01", OPEN_EXAM_ID, answersFor(1)));
        return tasks;
    }

    private static Callable<SubmissionStatus> submissionTask(ExamSystem system, String studentId,
                                                             String examId, Map<String, String> answers) {
        return () -> {
            SubmissionStatus status = system.submit(studentId, examId, answers);
            System.out.printf("[%s] %s -> %s : %s%n", Thread.currentThread().getName(), studentId, examId, status);
            return status;
        };
    }

    private static Map<String, String> answersFor(int studentNumber) {
        int profile = studentNumber % ANSWER_PROFILES;
        if (profile == 0) {
            return Map.of("Q1", THREAD_ANSWER, "Q2", SEMAPHORE_ANSWER, "Q3", RACE_ANSWER);
        }
        if (profile == 1) {
            return Map.of("Q1", "thread is a lightweight unit of execution",
                    "Q2", SEMAPHORE_ANSWER,
                    "Q3", "threads modify shared data and result depends on order");
        }
        return Map.of("Q1", "a process has its own memory",
                "Q2", "a semaphore limits threads that access a resource",
                "Q3", RACE_ANSWER);
    }

    private static String studentId(int number) {
        return String.format("S%02d", number);
    }

    private static void printSummary(Map<SubmissionStatus, Integer> statusCounts, List<Result> results,
                                     int failedEvaluations) {
        System.out.println();
        System.out.println("===== SUBMISSION SUMMARY =====");
        statusCounts.forEach((status, count) -> System.out.printf("%-17s %d%n", status, count));
        System.out.println();
        System.out.println("===== RESULTS =====");
        results.forEach(System.out::println);
        System.out.println();
        System.out.println("Results generated : " + results.size());
        System.out.println("Failed evaluations: " + failedEvaluations);
    }
}
