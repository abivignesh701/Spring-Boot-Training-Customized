package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentRepository repository;

    @Test
    void homePageDisplaysStudents() throws Exception {
        Student student = new Student("Arun", "arun@example.com", "Computer Science");
        when(repository.findAll()).thenReturn(List.of(student));
        when(repository.count()).thenReturn(1L);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("students"))
                .andExpect(model().attribute("studentCount", 1L));
    }

    @Test
    void createStudentRejectsDuplicateEmail() throws Exception {
        when(repository.existsByEmailIgnoreCase("arun@example.com")).thenReturn(true);

        mockMvc.perform(post("/students")
                        .param("name", "Arun")
                        .param("email", "arun@example.com")
                        .param("course", "AI & DS"))
                .andExpect(status().isOk())
                .andExpect(view().name("student-form"))
                .andExpect(model().attributeExists("emailError"));

        verify(repository, never()).save(any());
    }

    @Test
    void createStudentRedirectsOnSuccess() throws Exception {
        when(repository.existsByEmailIgnoreCase("arun@example.com")).thenReturn(false);

        mockMvc.perform(post("/students")
                        .param("name", "Arun")
                        .param("email", "arun@example.com")
                        .param("course", "AI & DS"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("success"));

        verify(repository).save(any(Student.class));
    }

    @Test
    void editMissingStudentRedirectsWithError() throws Exception {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/students/edit/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void deleteMissingStudentRedirectsWithError() throws Exception {
        when(repository.existsById(99L)).thenReturn(false);

        mockMvc.perform(post("/students/delete/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("error"));

        verify(repository, never()).deleteById(any());
    }
}
