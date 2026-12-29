package com.example.group11.kyc_backend.profile.repository;

import com.example.group11.kyc_backend.common.VerificationStatus;
import com.example.group11.kyc_backend.profile.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EducationRepository extends JpaRepository<Education, Long> {
    long countByStudent_IdAndStatus(Long studentId, VerificationStatus status);
    boolean existsByStudent_Id(Long studentId);
    Optional<Education> findByStudent_Id(Long studentId);
}
