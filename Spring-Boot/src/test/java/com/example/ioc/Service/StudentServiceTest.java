package com.example.ioc.Service;

import com.example.ioc.Model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class StudentServiceTest {

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService();
    }

    @Test
    void returnsInitialStudents() {
        assertEquals(2, studentService.getAllStudents().size());
        assertEquals("ram", studentService.getStudentByRollNo(1).getName());
    }

    @Test
    void throwsNotFoundForMissingRollNumber() {
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> studentService.getStudentByRollNo(999)
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void addsUpdatesAndDeletesStudent() {
        studentService.addStudent(new Student(3, "abi", "java"));
        assertEquals(3, studentService.getAllStudents().size());

        assertEquals("updated", studentService.updateStudent(new Student(3, "abi v", "spring boot")));
        assertEquals("spring boot", studentService.getStudentByRollNo(3).getTech());

        assertEquals("deleted", studentService.deleteStudentByRollNo(3));
        assertEquals(2, studentService.getAllStudents().size());
    }

    @Test
    void rejectsDuplicateRollNumber() {
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> studentService.addStudent(new Student(1, "duplicate", "java"))
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
