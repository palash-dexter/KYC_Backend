package com.example.group11.kyc_backend.projects.repository;

import com.example.group11.kyc_backend.common.VerificationStatus;
import com.example.group11.kyc_backend.projects.entity.Project;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @EntityGraph(attributePaths = "skills")
    List<Project> findAllByStudent_IdOrderByIdDesc(Long studentId);

    @EntityGraph(attributePaths = "skills")
    Optional<Project> findByIdAndStudent_Id(Long id, Long studentId);

    @EntityGraph(attributePaths = "skills")
    Optional<Project> findWithSkillsById(Long id);

    long countByStudent_IdAndStatus(Long studentId, VerificationStatus status);
}
