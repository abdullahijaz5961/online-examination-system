package com.exam.app;

import com.exam.TestData;
import com.exam.result.Grade;
import com.exam.result.Result;
import com.exam.student.Student;
import com.exam.submission.SubmissionStatus;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExamSystemConcurrencyTest {

    private static final int STUDENTS = 100;

    @Test
    void shouldProcessManySimultaneousSubmissionsAndGenerateAccurateResults() throws Exception {
        Clock duringExam = Clock.fixed(TestData.START.plus(Duration.ofMinutes(10)), ZoneOffset.UTC);
        ExamSystem system = new ExamSystem(duringExam, new ExamSystemSettings(10, 3, 4, 4));
        Map<SubmissionStatus, Integer> counts = new EnumMap<>(SubmissionStatus.class);
        try {
            system.createExam(TestData.exam());
            for (int i = 0; i < STUDENTS; i++) {
                system.registerStudent(new Student("S" + i, "Student " + i));
            }
            system.start();
            ExecutorService students = Executors.newFixedThreadPool(16);
            List<Callable<SubmissionStatus>> tasks = new ArrayList<>();
            for (int i = 0; i < STUDENTS; i++) {
                String studentId = "S" + i;
                Map<String, String> answers = i % 2 == 0 ? TestData.correctAnswers() : TestData.wrongAnswers();
                tasks.add(() -> system.submit(studentId, TestData.EXAM_ID, answers));
                tasks.add(() -> system.submit(studentId, TestData.EXAM_ID, answers));
            }
            try {
                for (Future<SubmissionStatus> future : students.invokeAll(tasks)) {
                    counts.merge(future.get(), 1, Integer::sum);
                }
            } finally {
                students.shutdown();
            }
        } finally {
            system.close();
        }

        assertEquals(STUDENTS, counts.get(SubmissionStatus.ACCEPTED).intValue());
        assertEquals(STUDENTS, counts.get(SubmissionStatus.DUPLICATE).intValue());
        List<Result> results = system.getResults();
        assertEquals(STUDENTS, results.size());
        assertEquals(0, system.getFailedEvaluations());
        assertEquals(Grade.A, system.findResult("S0", TestData.EXAM_ID).orElseThrow().getGrade());
        assertEquals(10, system.findResult("S0", TestData.EXAM_ID).orElseThrow().getObtainedMarks());
        assertEquals(Grade.F, system.findResult("S1", TestData.EXAM_ID).orElseThrow().getGrade());
        assertEquals(0, system.findResult("S1", TestData.EXAM_ID).orElseThrow().getObtainedMarks());
    }
}
