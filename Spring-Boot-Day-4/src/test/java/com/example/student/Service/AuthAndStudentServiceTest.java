package com.example.student.Service;

import com.example.student.Model.Student;
import com.example.student.Model.User;
import com.example.student.Repository.StudentRepository;
import com.example.student.Repository.UserRepository;
import com.example.student.Security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthAndStudentServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private AuthService authService;

    @InjectMocks
    private StudentService studentService;

    @Test
    void registerRejectsDuplicateUsername() {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(new User()));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.register("alice", "secret123", "ROLE_USER")
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerNormalizesRoleAndSavesUser() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");

        String result = authService.register(" admin ", "secret123", "admin");
        assertEquals("User registered successfully", result);
        verify(userRepository).save(argThat(u ->
                "admin".equals(u.getUsername()) && "ROLE_ADMIN".equals(u.getRole())));
    }

    @Test
    void getStudentByIdThrowsNotFoundWhenMissing() {
        when(studentRepository.findById("missing-id")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> studentService.getById("missing-id")
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void deleteStudentRejectsMissingId() {
        when(studentRepository.existsById("missing-id")).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> studentService.delete("missing-id")
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(studentRepository, never()).deleteById(any());
    }

    @Test
    void createStudentRejectsBlankName() {
        Student invalid = new Student();
        invalid.setName("  ");
        invalid.setEmail("test@example.com");

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> studentService.create(invalid)
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
}
