package com.example.skillbridge.controller;

import com.example.skillbridge.model.Skill;
import com.example.skillbridge.model.SkillLevel;
import com.example.skillbridge.repository.SkillRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api")
public class ResumeParserController {

    private final SkillRepository skillRepository;

    public ResumeParserController(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @PostMapping("/resume/upload")
    public ResponseEntity<?> uploadResume(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Uploaded file is empty.");
        }

        String filename = file.getOriginalFilename();
        if (filename == null) {
            return ResponseEntity.badRequest().body("Invalid file name.");
        }

        String extractedText = "";

        try {
            if (filename.toLowerCase().endsWith(".pdf")) {
                extractedText = extractTextFromPdf(file);
            } else if (filename.toLowerCase().endsWith(".txt")) {
                extractedText = new String(file.getBytes(), StandardCharsets.UTF_8);
            } else {
                return ResponseEntity.badRequest().body("Unsupported file type. Please upload a PDF or TXT file.");
            }
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to parse the file: " + e.getMessage());
        }

        // Search for matching skills from the database
        List<Skill> allSkills = skillRepository.findAll();
        List<DetectedSkillResponse> detectedSkills = new ArrayList<>();

        for (Skill skill : allSkills) {
            // Regex case-insensitive match on word boundaries
            // Pattern.quote ensures skill names with special characters (like C++) are matching safely
            String regex = "\\b" + Pattern.quote(skill.getName()) + "\\b";
            
            // Special overrides for names containing non-word characters at boundary (like C++ or C#)
            if (skill.getName().equalsIgnoreCase("C++")) {
                regex = "(?i)\\bc\\+\\+";
            } else if (skill.getName().equalsIgnoreCase("C#")) {
                regex = "(?i)\\bc\\#";
            } else if (skill.getName().equalsIgnoreCase("Node.js")) {
                regex = "(?i)\\bnode\\.js\\b";
            } else if (skill.getName().equalsIgnoreCase("Pandas/NumPy")) {
                regex = "(?i)\\b(pandas|numpy)\\b";
            } else if (skill.getName().equalsIgnoreCase("Cloud (AWS/Azure/GCP)")) {
                regex = "(?i)\\b(aws|azure|gcp|cloud)\\b";
            } else if (skill.getName().equalsIgnoreCase("Django/Flask")) {
                regex = "(?i)\\b(django|flask)\\b";
            }

            Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(extractedText);
            
            if (matcher.find()) {
                detectedSkills.add(new DetectedSkillResponse(
                        skill.getId(), 
                        skill.getName(), 
                        SkillLevel.INTERMEDIATE // Default level assigned for review
                ));
            }
        }

        return ResponseEntity.ok(detectedSkills);
    }

    private String extractTextFromPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    // Response DTO
    public static class DetectedSkillResponse {
        private Long skillId;
        private String name;
        private SkillLevel level;

        public DetectedSkillResponse(Long skillId, String name, SkillLevel level) {
            this.skillId = skillId;
            this.name = name;
            this.level = level;
        }

        public Long getSkillId() { return skillId; }
        public void setSkillId(Long skillId) { this.skillId = skillId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public SkillLevel getLevel() { return level; }
        public void setLevel(SkillLevel level) { this.level = level; }
    }
}
