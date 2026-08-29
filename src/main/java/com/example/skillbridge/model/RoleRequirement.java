package com.example.skillbridge.model;

import jakarta.persistence.*;

@Entity
@Table(name = "role_requirements")
public class RoleRequirement {
    @EmbeddedId
    private RoleRequirementId id;

    @ManyToOne
    @MapsId("roleId")
    @JoinColumn(name = "role_id")
    private Role role;

    @ManyToOne
    @MapsId("skillId")
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @Column(name = "importance_weight", nullable = false)
    private Integer importanceWeight;

    // Getters and Setters
    public RoleRequirementId getId() { return id; }
    public void setId(RoleRequirementId id) { this.id = id; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill = skill; }
    public Integer getImportanceWeight() { return importanceWeight; }
    public void setImportanceWeight(Integer importanceWeight) { this.importanceWeight = importanceWeight; }
}
