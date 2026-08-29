package com.example.skillbridge.controller;

import com.example.skillbridge.model.Skill;
import com.example.skillbridge.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ResumeParserControllerTest {

    private ResumeParserController controller;

    @Mock
    private SkillRepository skillRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new ResumeParserController(skillRepository);

        // Setup mock database skills
        Skill java = new Skill();
        java.setId(1L);
        java.setName("Java");

        Skill python = new Skill();
        python.setId(2L);
        python.setName("Python");

        Skill git = new Skill();
        git.setId(3L);
        git.setName("Git");

        Skill react = new Skill();
        react.setId(4L);
        react.setName("React");

        Skill node = new Skill();
        node.setId(5L);
        node.setName("Node.js");

        when(skillRepository.findAll()).thenReturn(Arrays.asList(java, python, git, react, node));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testUploadResume_TextFile_MatchesSkills() {
        String content = "Hello! I am a software engineer. I code in Python and Javascript. I also know Java and Git.";
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.txt", "text/plain", content.getBytes(StandardCharsets.UTF_8)
        );

        ResponseEntity<?> response = controller.uploadResume(file);
        
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        
        List<ResumeParserController.DetectedSkillResponse> list = (List<ResumeParserController.DetectedSkillResponse>) response.getBody();
        assertNotNull(list);
        assertEquals(3, list.size()); // Should match Java, Python, and Git. JavaScript and Node.js should not be added.
        
        boolean hasJava = list.stream().anyMatch(s -> s.getName().equals("Java"));
        boolean hasPython = list.stream().anyMatch(s -> s.getName().equals("Python"));
        boolean hasGit = list.stream().anyMatch(s -> s.getName().equals("Git"));
        
        assertTrue(hasJava);
        assertTrue(hasPython);
        assertTrue(hasGit);
    }

    @Test
    void testUploadResume_EmptyFile_ReturnsBadRequest() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.txt", "text/plain", new byte[0]
        );

        ResponseEntity<?> response = controller.uploadResume(file);
        
        assertNotNull(response);
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Uploaded file is empty.", response.getBody());
    }

    @Test
    void testUploadResume_UnsupportedType_ReturnsBadRequest() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.png", "image/png", "dummy-image-bytes".getBytes()
        );

        ResponseEntity<?> response = controller.uploadResume(file);
        
        assertNotNull(response);
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Unsupported file type. Please upload a PDF or TXT file.", response.getBody());
    }
}
