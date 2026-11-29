package com.example.ioc.Controller;

import com.example.ioc.Model.Student;
import com.example.ioc.Service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing in-memory student records.
 */
@RestController
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("students")
    public ResponseEntity<List<Student>> getAllStudent() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("students/{rno}")
    public ResponseEntity<Student> getStudentByRollNO(@PathVariable("rno") int rollno) {
        return ResponseEntity.ok(studentService.getStudentByRollNo(rollno));
    }

    @PostMapping("students")
    public ResponseEntity<String> addStudent(@RequestBody Student student) {
        studentService.addStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body("added");
    }

    @PutMapping("students")
    public ResponseEntity<String> updateStudent(@RequestBody Student student) {
        return ResponseEntity.ok(studentService.updateStudent(student));
    }

    @DeleteMapping("students/{rno}")
    public ResponseEntity<String> deleteById(@PathVariable("rno") int rollno) {
        return ResponseEntity.ok(studentService.deleteStudentByRollNo(rollno));
    }
}
