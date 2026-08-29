package com.example.skillbridge.repository;

import com.example.skillbridge.model.RoleRequirement;
import com.example.skillbridge.model.RoleRequirementId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoleRequirementRepository extends JpaRepository<RoleRequirement, RoleRequirementId> {
    List<RoleRequirement> findByRoleId(Long roleId);
}
