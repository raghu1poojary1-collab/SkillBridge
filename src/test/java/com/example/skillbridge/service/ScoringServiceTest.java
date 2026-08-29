package com.example.skillbridge.service;

import com.example.skillbridge.model.*;
import com.example.skillbridge.repository.RoleRequirementRepository;
import com.example.skillbridge.repository.RoleRepository;
import com.example.skillbridge.repository.UserSkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScoringServiceTest {

    private ScoringService scoringService;

    @Mock
    private RoleRepository roleRepository;
    @Mock
    private RoleRequirementRepository roleRequirementRepository;
    @Mock
    private UserSkillRepository userSkillRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        scoringService = new ScoringService(roleRepository, roleRequirementRepository, userSkillRepository);
    }

    @Test
    void testAnalyze_Success() {
        String sessionId = "test-session";
        Long roleId = 1L;

        // Mock Role
        Role javaDev = new Role();
        javaDev.setId(roleId);
        javaDev.setName("Java Developer");
        when(roleRepository.findById(roleId)).thenReturn(Optional.of(javaDev));

        // Mock Skills
        Skill java = new Skill();
        java.setId(101L);
        java.setName("Java");

        Skill sql = new Skill();
        sql.setId(102L);
        sql.setName("SQL");

        Skill git = new Skill();
        git.setId(103L);
        git.setName("Git");

        // Mock Role Requirements (Java: 5, SQL: 4, Git: 3)
        RoleRequirement reqJava = new RoleRequirement();
        reqJava.setRole(javaDev);
        reqJava.setSkill(java);
        reqJava.setImportanceWeight(5);

        RoleRequirement reqSql = new RoleRequirement();
        reqSql.setRole(javaDev);
        reqSql.setSkill(sql);
        reqSql.setImportanceWeight(4);

        RoleRequirement reqGit = new RoleRequirement();
        reqGit.setRole(javaDev);
        reqGit.setSkill(git);
        reqGit.setImportanceWeight(3);

        when(roleRequirementRepository.findByRoleId(roleId)).thenReturn(Arrays.asList(reqJava, reqSql, reqGit));

        // Mock User Skills (Java: ADVANCED [Strong], SQL: BEGINNER [Weak], Git: MISSING)
        UserSkill userJava = new UserSkill();
        userJava.setSkill(java);
        userJava.setLevel(SkillLevel.ADVANCED);

        UserSkill userSql = new UserSkill();
        userSql.setSkill(sql);
        userSql.setLevel(SkillLevel.BEGINNER);

        when(userSkillRepository.findByIdSessionId(sessionId)).thenReturn(Arrays.asList(userJava, userSql));

        // Execute analysis
        ScoringService.AnalysisResult result = scoringService.analyze(Arrays.asList(roleId), sessionId);

        // Verification
        assertNotNull(result);
        assertEquals(1, result.getRoleAnalyses().size());
        
        ScoringService.RoleAnalysis analysis = result.getRoleAnalyses().get(0);
        assertEquals("Java Developer", analysis.getRoleName());
        
        // Expected Match % calculation:
        // Java (Strong) = 5
        // SQL (Weak) = 4 * 0.5 = 2
        // Git (Missing) = 0
        // Total matched: 7. Total required: 12.
        // Match % = (7 / 12) * 100 = 58.3%
        assertEquals(58.3, analysis.getMatchPercentage());

        // Verify skill categories
        assertEquals(1, analysis.getStrongSkills().size());
        assertEquals("Java", analysis.getStrongSkills().get(0).getName());

        assertEquals(1, analysis.getWeakSkills().size());
        assertEquals("SQL", analysis.getWeakSkills().get(0).getName());

        assertEquals(1, analysis.getMissingSkills().size());
        assertEquals("Git", analysis.getMissingSkills().get(0).getName());

        // Verify Priority Gaps (Stage 8)
        // SQL Priority Score = 1 (role count) + 4 (avg weight) + 1 (weak status) = 6.0
        // Git Priority Score = 1 (role count) + 3 (avg weight) + 2 (missing status) = 6.0
        List<ScoringService.PrioritySkillDto> priorityGaps = result.getPrioritySkills();
        assertEquals(2, priorityGaps.size());
        
        ScoringService.PrioritySkillDto gap1 = priorityGaps.get(0);
        ScoringService.PrioritySkillDto gap2 = priorityGaps.get(1);

        assertEquals(6.0, gap1.getPriorityScore());
        assertEquals(6.0, gap2.getPriorityScore());
    }
}
