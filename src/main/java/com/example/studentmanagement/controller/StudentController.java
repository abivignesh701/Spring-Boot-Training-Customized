package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentController {
    private static final String DUPLICATE_EMAIL_MSG = "This email address is already registered.";

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("students", repository.findAll());
        model.addAttribute("studentCount", repository.count());
        return "students";
    }

    @GetMapping("/students/new")
    public String newStudent(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("pageTitle", "Add Student");
        return "student-form";
    }

    @PostMapping("/students")
    public String create(@Valid @ModelAttribute Student student,
                         BindingResult result, Model model,
                         RedirectAttributes redirect) {
        normalizeStudent(student);
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Add Student");
            return "student-form";
        }
        if (repository.existsByEmailIgnoreCase(student.getEmail())) {
            return duplicateEmailView(model, "Add Student");
        }
        try {
            repository.save(student);
            redirect.addFlashAttribute("success", "Student added successfully.");
        } catch (DataIntegrityViolationException ex) {
            return duplicateEmailView(model, "Add Student");
        }
        return "redirect:/";
    }

    @GetMapping("/students/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Student student = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student ID: " + id));
        model.addAttribute("student", student);
        model.addAttribute("pageTitle", "Edit Student");
        return "student-form";
    }

    @PostMapping("/students/update/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute Student student,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        normalizeStudent(student);
        student.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Student");
            return "student-form";
        }
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Invalid student ID: " + id);
        }
        if (repository.existsByEmailIgnoreCaseAndIdNot(student.getEmail(), id)) {
            return duplicateEmailView(model, "Edit Student");
        }
        try {
            repository.save(student);
            redirect.addFlashAttribute("success", "Student updated successfully.");
        } catch (DataIntegrityViolationException ex) {
            return duplicateEmailView(model, "Edit Student");
        }
        return "redirect:/";
    }

    @PostMapping("/students/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        if (!repository.existsById(id)) {
            redirect.addFlashAttribute("error", "Student not found for ID: " + id);
            return "redirect:/";
        }
        repository.deleteById(id);
        redirect.addFlashAttribute("success", "Student deleted successfully.");
        return "redirect:/";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleInvalidStudent(IllegalArgumentException ex, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", ex.getMessage());
        return "redirect:/";
    }

    private String duplicateEmailView(Model model, String pageTitle) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("emailError", DUPLICATE_EMAIL_MSG);
        return "student-form";
    }

    private void normalizeStudent(Student student) {
        if (student.getName() != null) {
            student.setName(student.getName().trim());
        }
        if (student.getEmail() != null) {
            student.setEmail(student.getEmail().trim());
        }
        if (student.getCourse() != null) {
            student.setCourse(student.getCourse().trim());
        }
    }
}
