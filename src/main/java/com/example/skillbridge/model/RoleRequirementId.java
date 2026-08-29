package com.example.skillbridge.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class RoleRequirementId implements Serializable {
    private Long roleId;
    private Long skillId;

    public RoleRequirementId() {}
    public RoleRequirementId(Long roleId, Long skillId) {
        this.roleId = roleId;
        this.skillId = skillId;
    }

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }
    public Long getSkillId() { return skillId; }
    public void setSkillId(Long skillId) { this.skillId = skillId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RoleRequirementId that = (RoleRequirementId) o;
        return Objects.equals(roleId, that.roleId) && Objects.equals(skillId, that.skillId);
    }
    @Override
    public int hashCode() {
        return Objects.hash(roleId, skillId);
    }
}
