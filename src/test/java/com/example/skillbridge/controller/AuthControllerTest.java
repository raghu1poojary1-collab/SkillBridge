package com.example.skillbridge.controller;

import com.example.skillbridge.model.User;
import com.example.skillbridge.repository.UserRepository;
import com.example.skillbridge.repository.UserSkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    private AuthController controller;

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserSkillRepository userSkillRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new AuthController(userRepository, userSkillRepository);
    }

    @Test
    void testSignup_Success() {
        AuthController.AuthRequest request = new AuthController.AuthRequest();
        request.setUsername("newuser");
        request.setPassword("password123");

        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());

        ResponseEntity<?> response = controller.registerUser(request);

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Account created successfully!", response.getBody());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testSignup_DuplicateUser_ReturnsBadRequest() {
        AuthController.AuthRequest request = new AuthController.AuthRequest();
        request.setUsername("existinguser");
        request.setPassword("password123");

        User existingUser = new User();
        existingUser.setUsername("existinguser");
        when(userRepository.findByUsername("existinguser")).thenReturn(Optional.of(existingUser));

        ResponseEntity<?> response = controller.registerUser(request);

        assertNotNull(response);
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Username is already taken.", response.getBody());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLogin_Success() {
        AuthController.AuthRequest request = new AuthController.AuthRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        User user = new User();
        user.setUsername("testuser");
        user.setPassword(hashPassword("password123")); // mock hashed password in database

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        MockHttpServletResponse response = new MockHttpServletResponse();
        
        ResponseEntity<?> responseEntity = controller.loginUser(request, "anon-uuid", response);
        
        assertNotNull(responseEntity);
        assertEquals(200, responseEntity.getStatusCode().value());
        assertEquals("Logged in successfully!", responseEntity.getBody());
        
        // Verify SB_USER Cookie was set
        assertNotNull(response.getCookie("SB_USER"));
        assertEquals("testuser", response.getCookie("SB_USER").getValue());
    }

    @Test
    void testLogin_InvalidCredentials_ReturnsUnauthorized() {
        AuthController.AuthRequest request = new AuthController.AuthRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        User user = new User();
        user.setUsername("testuser");
        user.setPassword(hashPassword("password123"));

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        MockHttpServletResponse response = new MockHttpServletResponse();
        
        ResponseEntity<?> responseEntity = controller.loginUser(request, "anon-uuid", response);
        
        assertNotNull(responseEntity);
        assertEquals(401, responseEntity.getStatusCode().value());
        assertEquals("Invalid username or password.", responseEntity.getBody());
        assertNull(response.getCookie("SB_USER"));
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception ex) {
            throw new RuntimeException("Hashing failed", ex);
        }
    }
}
