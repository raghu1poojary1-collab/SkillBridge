package com.example.skillbridge.controller;

import com.example.skillbridge.model.Skill;
import com.example.skillbridge.model.SkillLevel;
import com.example.skillbridge.model.UserSkill;
import com.example.skillbridge.model.UserSkillId;
import com.example.skillbridge.repository.SkillRepository;
import com.example.skillbridge.repository.UserSkillRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class SkillController {

    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final com.example.skillbridge.repository.SkillDetailRepository skillDetailRepository;

    public SkillController(SkillRepository skillRepository, 
                           UserSkillRepository userSkillRepository,
                           com.example.skillbridge.repository.SkillDetailRepository skillDetailRepository) {
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
        this.skillDetailRepository = skillDetailRepository;
    }

    @GetMapping("/skills")
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    @PostMapping("/user-skills")
    public ResponseEntity<Void> saveUserSkills(
            @RequestBody List<UserSkillRequest> requests,
            @CookieValue(value = "SB_USER", required = false) String username,
            @CookieValue(value = "SB_SESSION", required = false) String anonymousSessionId,
            HttpServletResponse response) {

        String activeSessionId = (username != null && !username.trim().isEmpty()) ? username.trim() : anonymousSessionId;

        if (activeSessionId == null || activeSessionId.isEmpty()) {
            activeSessionId = UUID.randomUUID().toString();
            Cookie cookie = new Cookie("SB_SESSION", activeSessionId);
            cookie.setPath("/");
            cookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
            cookie.setHttpOnly(true);
            response.addCookie(cookie);
        }

        // Clean existing skills for the active session
        List<UserSkill> existing = userSkillRepository.findByIdSessionId(activeSessionId);
        userSkillRepository.deleteAll(existing);

        // Save new skills
        for (UserSkillRequest req : requests) {
            Skill skill = skillRepository.findById(req.getSkillId()).orElse(null);
            if (skill != null) {
                UserSkill userSkill = new UserSkill();
                userSkill.setId(new UserSkillId(activeSessionId, req.getSkillId()));
                userSkill.setSkill(skill);
                userSkill.setLevel(req.getLevel());
                userSkillRepository.save(userSkill);
            }
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/user-skills")
    public ResponseEntity<List<UserSkillResponse>> getUserSkills(
            @CookieValue(value = "SB_USER", required = false) String username,
            @CookieValue(value = "SB_SESSION", required = false) String anonymousSessionId) {
        
        String activeSessionId = (username != null && !username.trim().isEmpty()) ? username.trim() : anonymousSessionId;

        if (activeSessionId == null || activeSessionId.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }

        List<UserSkill> userSkills = userSkillRepository.findByIdSessionId(activeSessionId);
        List<UserSkillResponse> response = userSkills.stream()
                .map(us -> new UserSkillResponse(us.getSkill().getId(), us.getSkill().getName(), us.getLevel()))
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/skills/{id}/details")
    public ResponseEntity<com.example.skillbridge.model.SkillDetail> getSkillDetails(@PathVariable("id") Long skillId) {
        return skillDetailRepository.findById(skillId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    // Fallback detailed model for skills not explicitly seeded in Stage 1
                    Skill skill = skillRepository.findById(skillId).orElse(null);
                    if (skill == null) {
                        return ResponseEntity.notFound().build();
                    }
                    com.example.skillbridge.model.SkillDetail fallback = new com.example.skillbridge.model.SkillDetail();
                    fallback.setId(skillId);
                    fallback.setSkill(skill);
                    fallback.setWhyItMatters("This is a core skill for modern software development roles.");
                    fallback.setWhatToLearn("1. Understand the core syntax and principles.\n2. Work with related APIs and frameworks.\n3. Build small scripts or components.");
                    fallback.setPracticeProject("Create a simple application using this skill to solve a real-world problem.");
                    return ResponseEntity.ok(fallback);
                });
    }

    public static class UserSkillRequest {
        private Long skillId;
        private SkillLevel level;

        // Getters & Setters
        public Long getSkillId() { return skillId; }
        public void setSkillId(Long skillId) { this.skillId = skillId; }
        public SkillLevel getLevel() { return level; }
        public void setLevel(SkillLevel level) { this.level = level; }
    }

    public static class UserSkillResponse {
        private Long skillId;
        private String name;
        private SkillLevel level;

        public UserSkillResponse(Long skillId, String name, SkillLevel level) {
            this.skillId = skillId;
            this.name = name;
            this.level = level;
        }

        // Getters & Setters
        public Long getSkillId() { return skillId; }
        public void setSkillId(Long skillId) { this.skillId = skillId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public SkillLevel getLevel() { return level; }
        public void setLevel(SkillLevel level) { this.level = level; }
    }
}
