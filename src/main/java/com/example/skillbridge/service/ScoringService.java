package com.example.skillbridge.service;

import com.example.skillbridge.model.*;
import com.example.skillbridge.repository.RoleRequirementRepository;
import com.example.skillbridge.repository.RoleRepository;
import com.example.skillbridge.repository.UserSkillRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScoringService {

    private final RoleRepository roleRepository;
    private final RoleRequirementRepository roleRequirementRepository;
    private final UserSkillRepository userSkillRepository;

    public ScoringService(RoleRepository roleRepository,
                          RoleRequirementRepository roleRequirementRepository,
                          UserSkillRepository userSkillRepository) {
        this.roleRepository = roleRepository;
        this.roleRequirementRepository = roleRequirementRepository;
        this.userSkillRepository = userSkillRepository;
    }

    public AnalysisResult analyze(List<Long> roleIds, String sessionId) {
        List<UserSkill> userSkills = userSkillRepository.findByIdSessionId(sessionId);
        Map<Long, SkillLevel> userSkillMap = userSkills.stream()
                .collect(Collectors.toMap(
                        us -> us.getSkill().getId(),
                        UserSkill::getLevel
                ));

        List<RoleAnalysis> roleAnalyses = new ArrayList<>();
        double totalMatchPercentage = 0.0;

        for (Long roleId : roleIds) {
            Role role = roleRepository.findById(roleId).orElse(null);
            if (role == null) continue;

            List<RoleRequirement> requirements = roleRequirementRepository.findByRoleId(roleId);

            List<SkillAnalysisDto> strongSkills = new ArrayList<>();
            List<SkillAnalysisDto> weakSkills = new ArrayList<>();
            List<SkillAnalysisDto> missingSkills = new ArrayList<>();

            double weightedScore = 0.0;
            double totalWeight = 0.0;

            for (RoleRequirement req : requirements) {
                Skill skill = req.getSkill();
                int weight = req.getImportanceWeight();
                totalWeight += weight;

                SkillLevel userLevel = userSkillMap.get(skill.getId());
                SkillAnalysisDto skillDto = new SkillAnalysisDto(skill.getId(), skill.getName(), weight, userLevel);

                if (userLevel == null) {
                    missingSkills.add(skillDto);
                } else if (userLevel == SkillLevel.INTERMEDIATE || userLevel == SkillLevel.ADVANCED) {
                    strongSkills.add(skillDto);
                    weightedScore += weight;
                } else if (userLevel == SkillLevel.BEGINNER) {
                    weakSkills.add(skillDto);
                    weightedScore += (weight * 0.5);
                }
            }

            double matchPercentage = totalWeight > 0 ? (weightedScore / totalWeight) * 100 : 0.0;
            totalMatchPercentage += matchPercentage;

            roleAnalyses.add(new RoleAnalysis(
                    role.getId(),
                    role.getName(),
                    Math.round(matchPercentage * 10.0) / 10.0, // round to 1 decimal place
                    strongSkills,
                    weakSkills,
                    missingSkills
            ));
        }

        double overallReadiness = roleAnalyses.isEmpty() ? 0.0 : totalMatchPercentage / roleAnalyses.size();
        overallReadiness = Math.round(overallReadiness * 10.0) / 10.0;

        // Compute Priority Gaps (Stage 8)
        Map<Long, List<Integer>> skillToWeights = new HashMap<>();
        Map<Long, String> skillToName = new HashMap<>();

        for (RoleAnalysis ra : roleAnalyses) {
            for (SkillAnalysisDto s : ra.getWeakSkills()) {
                skillToWeights.computeIfAbsent(s.getSkillId(), k -> new ArrayList<>()).add(s.getImportanceWeight());
                skillToName.put(s.getSkillId(), s.getName());
            }
            for (SkillAnalysisDto s : ra.getMissingSkills()) {
                skillToWeights.computeIfAbsent(s.getSkillId(), k -> new ArrayList<>()).add(s.getImportanceWeight());
                skillToName.put(s.getSkillId(), s.getName());
            }
        }

        List<PrioritySkillDto> prioritySkills = new ArrayList<>();
        for (Map.Entry<Long, List<Integer>> entry : skillToWeights.entrySet()) {
            Long skillId = entry.getKey();
            List<Integer> weights = entry.getValue();
            String name = skillToName.get(skillId);

            int numRoles = weights.size();
            double avgWeight = weights.stream().mapToInt(Integer::intValue).average().orElse(0.0);

            SkillLevel level = userSkillMap.get(skillId);
            double statusScore = (level == SkillLevel.BEGINNER) ? 1.0 : 2.0;
            String status = (level == SkillLevel.BEGINNER) ? "WEAK" : "MISSING";

            double score = numRoles + avgWeight + statusScore;
            score = Math.round(score * 10.0) / 10.0;

            prioritySkills.add(new PrioritySkillDto(skillId, name, score, status));
        }

        // Sort descending by priority score
        prioritySkills.sort((a, b) -> Double.compare(b.getPriorityScore(), a.getPriorityScore()));

        // Bucket into Priority 1, 2, 3 (thirds)
        int totalPrioritySkills = prioritySkills.size();
        int firstThirdEnd = (int) Math.ceil(totalPrioritySkills / 3.0);
        int secondThirdEnd = (int) Math.ceil(2 * totalPrioritySkills / 3.0);

        for (int i = 0; i < totalPrioritySkills; i++) {
            PrioritySkillDto ps = prioritySkills.get(i);
            if (i < firstThirdEnd) {
                ps.setBucket("Priority 1");
            } else if (i < secondThirdEnd) {
                ps.setBucket("Priority 2");
            } else {
                ps.setBucket("Priority 3");
            }
        }

        // Map user's full skills list (Stage 12)
        List<UserSkillDto> userSkillDtos = userSkills.stream()
                .map(us -> new UserSkillDto(us.getSkill().getId(), us.getSkill().getName(), us.getLevel()))
                .collect(Collectors.toList());

        return new AnalysisResult(overallReadiness, roleAnalyses, prioritySkills, userSkillDtos);
    }

    // DTO Structures
    public static class AnalysisResult {
        private double overallReadiness;
        private List<RoleAnalysis> roleAnalyses;
        private List<PrioritySkillDto> prioritySkills;
        private List<UserSkillDto> userSkills;

        public AnalysisResult(double overallReadiness, List<RoleAnalysis> roleAnalyses, 
                              List<PrioritySkillDto> prioritySkills, List<UserSkillDto> userSkills) {
            this.overallReadiness = overallReadiness;
            this.roleAnalyses = roleAnalyses;
            this.prioritySkills = prioritySkills;
            this.userSkills = userSkills;
        }

        public double getOverallReadiness() { return overallReadiness; }
        public void setSelfOverallReadiness(double overallReadiness) { this.overallReadiness = overallReadiness; }
        public List<RoleAnalysis> getRoleAnalyses() { return roleAnalyses; }
        public void setRoleAnalyses(List<RoleAnalysis> roleAnalyses) { this.roleAnalyses = roleAnalyses; }
        public List<PrioritySkillDto> getPrioritySkills() { return prioritySkills; }
        public void setPrioritySkills(List<PrioritySkillDto> prioritySkills) { this.prioritySkills = prioritySkills; }
        public List<UserSkillDto> getUserSkills() { return userSkills; }
        public void setUserSkills(List<UserSkillDto> userSkills) { this.userSkills = userSkills; }
    }

    public static class RoleAnalysis {
        private Long roleId;
        private String roleName;
        private double matchPercentage;
        private List<SkillAnalysisDto> strongSkills;
        private List<SkillAnalysisDto> weakSkills;
        private List<SkillAnalysisDto> missingSkills;

        public RoleAnalysis(Long roleId, String roleName, double matchPercentage,
                            List<SkillAnalysisDto> strongSkills,
                            List<SkillAnalysisDto> weakSkills,
                            List<SkillAnalysisDto> missingSkills) {
            this.roleId = roleId;
            this.roleName = roleName;
            this.matchPercentage = matchPercentage;
            this.strongSkills = strongSkills;
            this.weakSkills = weakSkills;
            this.missingSkills = missingSkills;
        }

        public Long getRoleId() { return roleId; }
        public void setRoleId(Long roleId) { this.roleId = roleId; }
        public String getRoleName() { return roleName; }
        public void setRoleName(String roleName) { this.roleName = roleName; }
        public double getMatchPercentage() { return matchPercentage; }
        public void setMatchPercentage(double matchPercentage) { this.matchPercentage = matchPercentage; }
        public List<SkillAnalysisDto> getStrongSkills() { return strongSkills; }
        public void setStrongSkills(List<SkillAnalysisDto> strongSkills) { this.strongSkills = strongSkills; }
        public List<SkillAnalysisDto> getWeakSkills() { return weakSkills; }
        public void setWeakSkills(List<SkillAnalysisDto> weakSkills) { this.weakSkills = weakSkills; }
        public List<SkillAnalysisDto> getMissingSkills() { return missingSkills; }
        public void setMissingSkills(List<SkillAnalysisDto> missingSkills) { this.missingSkills = missingSkills; }
    }

    public static class SkillAnalysisDto {
        private Long skillId;
        private String name;
        private int importanceWeight;
        private SkillLevel userLevel;

        public SkillAnalysisDto(Long skillId, String name, int importanceWeight, SkillLevel userLevel) {
            this.skillId = skillId;
            this.name = name;
            this.importanceWeight = importanceWeight;
            this.userLevel = userLevel;
        }

        public Long getSkillId() { return skillId; }
        public void setSkillId(Long skillId) { this.skillId = skillId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getImportanceWeight() { return importanceWeight; }
        public void setImportanceWeight(int importanceWeight) { this.importanceWeight = importanceWeight; }
        public SkillLevel getUserLevel() { return userLevel; }
        public void setUserLevel(SkillLevel userLevel) { this.userLevel = userLevel; }
    }

    public static class PrioritySkillDto {
        private Long skillId;
        private String name;
        private double priorityScore;
        private String status;
        private String bucket; // "Priority 1", "Priority 2", "Priority 3"

        public PrioritySkillDto(Long skillId, String name, double priorityScore, String status) {
            this.skillId = skillId;
            this.name = name;
            this.priorityScore = priorityScore;
            this.status = status;
        }

        public Long getSkillId() { return skillId; }
        public void setSkillId(Long skillId) { this.skillId = skillId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public double getPriorityScore() { return priorityScore; }
        public void setPriorityScore(double priorityScore) { this.priorityScore = priorityScore; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getBucket() { return bucket; }
        public void setBucket(String bucket) { this.bucket = bucket; }
    }

    public static class UserSkillDto {
        private Long skillId;
        private String name;
        private SkillLevel level;

        public UserSkillDto(Long skillId, String name, SkillLevel level) {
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
