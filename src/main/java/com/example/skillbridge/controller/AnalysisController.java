package com.example.skillbridge.controller;

import com.example.skillbridge.service.ScoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final ScoringService scoringService;

    public AnalysisController(ScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @GetMapping("/analysis")
    public ResponseEntity<ScoringService.AnalysisResult> getAnalysis(
            @RequestParam("roles") String rolesParam,
            @CookieValue(value = "SB_USER", required = false) String username,
            @CookieValue(value = "SB_SESSION", required = false) String anonymousSessionId) {

        if (rolesParam == null || rolesParam.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        List<Long> roleIds = Arrays.stream(rolesParam.split(","))
                .map(String::trim)
                .map(Long::parseLong)
                .collect(Collectors.toList());

        String activeSessionId = (username != null && !username.trim().isEmpty()) ? username.trim() : anonymousSessionId;
        String session = (activeSessionId != null) ? activeSessionId : "";
        ScoringService.AnalysisResult result = scoringService.analyze(roleIds, session);
        return ResponseEntity.ok(result);
    }
}
