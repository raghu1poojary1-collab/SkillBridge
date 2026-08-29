package com.example.skillbridge.repository;

import com.example.skillbridge.model.UserSkill;
import com.example.skillbridge.model.UserSkillId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserSkillRepository extends JpaRepository<UserSkill, UserSkillId> {
    List<UserSkill> findByIdSessionId(String sessionId);
}
