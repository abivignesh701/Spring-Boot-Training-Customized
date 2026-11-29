package com.example.ioc.Service;

import com.example.ioc.Model.Student;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * In-memory student service supporting basic CRUD operations by roll number.
 */
@Service
public class StudentService {

    private final List<Student> students = new ArrayList<>(
            Arrays.asList(
                    new Student(1, "ram", "spring"),
                    new Student(2, "ravi", "javascript")
            )
    );

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public Student getStudentByRollNo(int rollno) {
        int index = findIndexByRollNo(rollno);
        if (index < 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Student not found with roll number: " + rollno);
        }
        return students.get(index);
    }

    public void addStudent(Student student) {
        if (student == null || student.getName() == null || student.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student name is required");
        }
        if (findIndexByRollNo(student.getRno()) >= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Student already exists with roll number: " + student.getRno());
        }
        students.add(student);
    }

    public String updateStudent(Student student) {
        if (student == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student payload is required");
        }
        int index = findIndexByRollNo(student.getRno());
        if (index < 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Student not found with roll number: " + student.getRno());
        }
        students.set(index, student);
        return "updated";
    }

    public String deleteStudentByRollNo(int rollno) {
        int index = findIndexByRollNo(rollno);
        if (index < 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Student not found with roll number: " + rollno);
        }
        students.remove(index);
        return "deleted";
    }

    private int findIndexByRollNo(int rollno) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getRno() == rollno) {
                return i;
            }
        }
        return -1;
    }
}
