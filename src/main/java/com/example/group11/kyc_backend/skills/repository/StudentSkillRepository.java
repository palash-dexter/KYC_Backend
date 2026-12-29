package com.example.group11.kyc_backend.skills.repository;

import com.example.group11.kyc_backend.common.VerificationStatus;
import com.example.group11.kyc_backend.skills.entity.StudentSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentSkillRepository extends JpaRepository<StudentSkill, Long> {
    List<StudentSkill> findAllByStudent_IdOrderByIdDesc(Long studentId);
    Optional<StudentSkill> findByIdAndStudent_Id(Long id, Long studentId);
    Optional<StudentSkill> findByStudent_IdAndSkill_Id(Long studentId, Long skillId);
    long countByStudent_IdAndStatus(Long studentId, VerificationStatus status);
    Optional<StudentSkill> findByIdAndStudent_IdAndSkill_Id(Long id, Long studentId, Long skillId);
}
