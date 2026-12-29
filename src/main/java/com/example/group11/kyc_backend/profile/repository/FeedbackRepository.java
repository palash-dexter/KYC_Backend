package com.example.group11.kyc_backend.profile.repository;

import com.example.group11.kyc_backend.profile.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findAllByStudent_IdOrderByIdDesc(Long studentId);
    Optional<Feedback> findByIdAndStudent_Id(Long id, Long studentId);
}
