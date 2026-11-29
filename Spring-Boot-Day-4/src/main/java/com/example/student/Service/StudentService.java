package com.example.student.Service;

import com.example.student.Model.Student;
import com.example.student.Repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    public Student create(Student student) {
        validateStudent(student);
        return studentRepository.save(student);
    }

    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    public Student getById(String id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + id));
    }

    public Student update(String id, Student updated) {
        validateStudent(updated);
        Student existing = getById(id);
        existing.setName(updated.getName().trim());
        existing.setEmail(updated.getEmail().trim());
        existing.setCourse(updated.getCourse() != null ? updated.getCourse().trim() : null);
        existing.setAge(updated.getAge());
        return studentRepository.save(existing);
    }

    public void delete(String id) {
        if (!studentRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + id);
        }
        studentRepository.deleteById(id);
    }

    public List<Student> getByCourse(String course) {
        return studentRepository.findByCourse(course);
    }

    private void validateStudent(Student student) {
        if (student == null || student.getName() == null || student.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student name is required");
        }
        if (student.getEmail() == null || student.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student email is required");
        }
        if (student.getAge() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student age cannot be negative");
        }
    }
}
