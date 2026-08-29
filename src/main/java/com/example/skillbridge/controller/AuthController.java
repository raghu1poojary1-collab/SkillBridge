package com.example.skillbridge.controller;

import com.example.skillbridge.model.User;
import com.example.skillbridge.model.UserSkill;
import com.example.skillbridge.model.UserSkillId;
import com.example.skillbridge.repository.UserRepository;
import com.example.skillbridge.repository.UserSkillRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;

    public AuthController(UserRepository userRepository, UserSkillRepository userSkillRepository) {
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody AuthRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty() ||
            request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Username and password are required.");
        }

        String username = request.getUsername().trim();
        if (userRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest().body("Username is already taken.");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(hashPassword(request.getPassword()));
        userRepository.save(user);

        return ResponseEntity.ok("Account created successfully!");
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @RequestBody AuthRequest request,
            @CookieValue(value = "SB_SESSION", required = false) String anonymousSessionId,
            HttpServletResponse response) {

        if (request.getUsername() == null || request.getPassword() == null) {
            return ResponseEntity.badRequest().body("Username and password are required.");
        }

        Optional<User> userOpt = userRepository.findByUsername(request.getUsername().trim());
        if (userOpt.isEmpty() || !userOpt.get().getPassword().equals(hashPassword(request.getPassword()))) {
            return ResponseEntity.status(401).body("Invalid username or password.");
        }

        String username = userOpt.get().getUsername();

        // 1. Migrate Anonymous Skills to User Account
        if (anonymousSessionId != null && !anonymousSessionId.trim().isEmpty()) {
            migrateSkills(anonymousSessionId, username);
        }

        // 2. Set Auth Cookie (containing username)
        Cookie authCookie = new Cookie("SB_USER", username);
        authCookie.setPath("/");
        authCookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
        authCookie.setHttpOnly(true);
        response.addCookie(cookieClean(authCookie));

        return ResponseEntity.ok("Logged in successfully!");
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser(HttpServletResponse response) {
        // Clear SB_USER cookie
        Cookie authCookie = new Cookie("SB_USER", "");
        authCookie.setPath("/");
        authCookie.setMaxAge(0);
        authCookie.setHttpOnly(true);
        response.addCookie(authCookie);

        // Clear SB_SESSION cookie so guest user starts fresh
        Cookie sessionCookie = new Cookie("SB_SESSION", "");
        sessionCookie.setPath("/");
        sessionCookie.setMaxAge(0);
        sessionCookie.setHttpOnly(true);
        response.addCookie(sessionCookie);

        return ResponseEntity.ok("Logged out successfully!");
    }

    @GetMapping("/status")
    public ResponseEntity<?> getAuthStatus(@CookieValue(value = "SB_USER", required = false) String username) {
        if (username == null || username.trim().isEmpty()) {
            return ResponseEntity.ok(new StatusResponse(false, null));
        }
        return ResponseEntity.ok(new StatusResponse(true, username));
    }

    private void migrateSkills(String anonymousSessionId, String username) {
        List<UserSkill> anonymousSkills = userSkillRepository.findByIdSessionId(anonymousSessionId);
        if (anonymousSkills.isEmpty()) return;

        // Fetch target account's existing skills to avoid duplicates
        List<UserSkill> userSkills = userSkillRepository.findByIdSessionId(username);

        for (UserSkill anonSkill : anonymousSkills) {
            boolean exists = userSkills.stream()
                    .anyMatch(us -> us.getSkill().getId().equals(anonSkill.getSkill().getId()));
            
            if (!exists) {
                // Save under user account
                UserSkill migrated = new UserSkill();
                migrated.setId(new UserSkillId(username, anonSkill.getSkill().getId()));
                migrated.setSkill(anonSkill.getSkill());
                migrated.setLevel(anonSkill.getLevel());
                userSkillRepository.save(migrated);
            }
        }

        // Clean up anonymous skills
        userSkillRepository.deleteAll(anonymousSkills);
    }

    private Cookie cookieClean(Cookie cookie) {
        return cookie;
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

    // Request DTO
    public static class AuthRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    // Status DTO
    public static class StatusResponse {
        private boolean authenticated;
        private String username;

        public StatusResponse(boolean authenticated, String username) {
            this.authenticated = authenticated;
            this.username = username;
        }

        public boolean isAuthenticated() { return authenticated; }
        public void setAuthenticated(boolean authenticated) { this.authenticated = authenticated; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
    }
}
