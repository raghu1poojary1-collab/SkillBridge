package com.example.skillbridge.model;

import jakarta.persistence.*;

@Entity
@Table(name = "skill_details")
public class SkillDetail {
    @Id
    @Column(name = "skill_id")
    private Long id; // Corresponds to skill_id

    @OneToOne
    @MapsId
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @Column(name = "why_it_matters", columnDefinition = "TEXT")
    private String whyItMatters;

    @Column(name = "what_to_learn", columnDefinition = "TEXT")
    private String whatToLearn;

    @Column(name = "practice_project", columnDefinition = "TEXT")
    private String practiceProject;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill = skill; }
    public String getWhyItMatters() { return whyItMatters; }
    public void setWhyItMatters(String whyItMatters) { this.whyItMatters = whyItMatters; }
    public String getWhatToLearn() { return whatToLearn; }
    public void setWhatToLearn(String whatToLearn) { this.whatToLearn = whatToLearn; }
    public String getPracticeProject() { return practiceProject; }
    public void setPracticeProject(String practiceProject) { this.practiceProject = practiceProject; }
}
