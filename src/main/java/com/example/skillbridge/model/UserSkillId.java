package com.example.skillbridge.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class UserSkillId implements Serializable {
    private String sessionId;
    private Long skillId;

    public UserSkillId() {}
    public UserSkillId(String sessionId, Long skillId) {
        this.sessionId = sessionId;
        this.skillId = skillId;
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public Long getSkillId() { return skillId; }
    public void setSkillId(Long skillId) { this.skillId = skillId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserSkillId that = (UserSkillId) o;
        return Objects.equals(sessionId, that.sessionId) && Objects.equals(skillId, that.skillId);
    }
    @Override
    public int hashCode() {
        return Objects.hash(sessionId, skillId);
    }
}
