package com.exam.student;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentServiceTest {

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService();
    }

    @Test
    void shouldRegisterStudent() {
        studentService.registerStudent(new Student("S01", "Ali"));

        assertTrue(studentService.isRegistered("S01"));
        assertEquals("Ali", studentService.findStudent("S01").orElseThrow().getName());
    }

    @Test
    void shouldRejectDuplicateRegistration() {
        studentService.registerStudent(new Student("S01", "Ali"));

        assertThrows(IllegalStateException.class,
                () -> studentService.registerStudent(new Student("S01", "Ahmed")));
    }

    @Test
    void shouldReportUnknownStudentAsNotRegistered() {
        assertFalse(studentService.isRegistered("S99"));
        assertFalse(studentService.isRegistered(null));
    }

    @Test
    void shouldRejectBlankStudentId() {
        assertThrows(IllegalArgumentException.class, () -> new Student(" ", "Ali"));
    }

    @Test
    void shouldRejectMissingStudentName() {
        assertThrows(IllegalArgumentException.class, () -> new Student("S01", null));
    }
}
