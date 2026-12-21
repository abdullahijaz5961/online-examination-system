package com.exam.student;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class StudentService {

    private final Map<String, Student> students = new ConcurrentHashMap<>();

    public void registerStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student is required.");
        }
        if (students.putIfAbsent(student.getId(), student) != null) {
            throw new IllegalStateException("Student already registered: " + student.getId());
        }
    }

    public boolean isRegistered(String studentId) {
        return studentId != null && students.containsKey(studentId);
    }

    public Optional<Student> findStudent(String studentId) {
        return Optional.ofNullable(students.get(studentId));
    }

    public int studentCount() {
        return students.size();
    }
}
