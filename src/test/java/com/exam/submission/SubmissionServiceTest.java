package com.exam.submission;

import com.exam.TestData;
import com.exam.examination.ExamService;
import com.exam.student.Student;
import com.exam.student.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubmissionServiceTest {

    private StudentService studentService;
    private ExamService examService;
    private DuplicateSubmissionGuard guard;
    private SubmissionQueue queue;

    @BeforeEach
    void setUp() {
        studentService = new StudentService();
        examService = new ExamService();
        guard = new DuplicateSubmissionGuard();
        queue = new SubmissionQueue(200);
        examService.createExam(TestData.exam());
        studentService.registerStudent(new Student("S01", "Ali"));
    }

    private SubmissionService serviceAt(Instant moment) {
        return new SubmissionService(studentService, examService, guard, queue, Clock.fixed(moment, ZoneOffset.UTC));
    }

    @Test
    void shouldAcceptValidSubmissionAndQueueIt() throws Exception {
        SubmissionService service = serviceAt(TestData.START.plus(Duration.ofMinutes(30)));

        SubmissionStatus status = service.submit("S01", TestData.EXAM_ID, TestData.correctAnswers());

        assertEquals(SubmissionStatus.ACCEPTED, status);
        assertEquals(1, queue.size());
        Submission queued = queue.poll(Duration.ofMillis(100)).orElseThrow();
        assertEquals("S01", queued.getStudentId());
        assertEquals(TestData.THREAD_ANSWER, queued.answerFor("Q1"));
    }

    @Test
    void shouldRejectDuplicateSubmission() {
        SubmissionService service = serviceAt(TestData.START.plus(Duration.ofMinutes(30)));
        service.submit("S01", TestData.EXAM_ID, TestData.correctAnswers());

        SubmissionStatus second = service.submit("S01", TestData.EXAM_ID, TestData.wrongAnswers());

        assertEquals(SubmissionStatus.DUPLICATE, second);
        assertEquals(1, queue.size());
    }

    @Test
    void shouldAcceptSubmissionExactlyAtDeadline() {
        SubmissionService service = serviceAt(TestData.DEADLINE);

        assertEquals(SubmissionStatus.ACCEPTED, service.submit("S01", TestData.EXAM_ID, TestData.correctAnswers()));
    }

    @Test
    void shouldRejectSubmissionAfterDeadline() {
        SubmissionService service = serviceAt(TestData.DEADLINE.plusSeconds(1));

        SubmissionStatus status = service.submit("S01", TestData.EXAM_ID, TestData.correctAnswers());

        assertEquals(SubmissionStatus.DEADLINE_PASSED, status);
        assertTrue(queue.isEmpty());
    }

    @Test
    void shouldRejectSubmissionBeforeExamStarts() {
        SubmissionService service = serviceAt(TestData.START.minusSeconds(1));

        assertEquals(SubmissionStatus.EXAM_NOT_STARTED,
                service.submit("S01", TestData.EXAM_ID, TestData.correctAnswers()));
    }

    @Test
    void shouldRejectUnknownStudent() {
        SubmissionService service = serviceAt(TestData.START.plus(Duration.ofMinutes(30)));

        assertEquals(SubmissionStatus.UNKNOWN_STUDENT,
                service.submit("S99", TestData.EXAM_ID, TestData.correctAnswers()));
    }

    @Test
    void shouldRejectUnknownExam() {
        SubmissionService service = serviceAt(TestData.START.plus(Duration.ofMinutes(30)));

        assertEquals(SubmissionStatus.UNKNOWN_EXAM, service.submit("S01", "NO-EXAM", TestData.correctAnswers()));
    }

    @Test
    void shouldAcceptOnlyOneOfManySimultaneousSubmissionsFromSameStudent() throws Exception {
        SubmissionService service = serviceAt(TestData.START.plus(Duration.ofMinutes(30)));
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<Callable<SubmissionStatus>> attempts = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            attempts.add(() -> service.submit("S01", TestData.EXAM_ID, TestData.correctAnswers()));
        }
        int accepted = 0;
        int duplicates = 0;
        try {
            for (Future<SubmissionStatus> future : executor.invokeAll(attempts)) {
                if (future.get() == SubmissionStatus.ACCEPTED) {
                    accepted++;
                } else if (future.get() == SubmissionStatus.DUPLICATE) {
                    duplicates++;
                }
            }
        } finally {
            executor.shutdown();
        }

        assertEquals(1, accepted);
        assertEquals(49, duplicates);
        assertEquals(1, queue.size());
    }
}
