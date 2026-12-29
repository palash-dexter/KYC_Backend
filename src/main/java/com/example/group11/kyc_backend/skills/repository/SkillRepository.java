package com.example.group11.kyc_backend.skills.repository;

import com.example.group11.kyc_backend.skills.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findAllByOrderByNameAsc();
    Optional<Skill> findByNameIgnoreCase(String name);
}
