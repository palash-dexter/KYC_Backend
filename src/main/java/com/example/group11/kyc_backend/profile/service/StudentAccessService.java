package com.example.group11.kyc_backend.profile.service;

import com.example.group11.kyc_backend.common.CurrentUser;
import com.example.group11.kyc_backend.exception.ResourceNotFoundException;
import com.example.group11.kyc_backend.profile.entity.StudentProfile;
import com.example.group11.kyc_backend.profile.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentAccessService {
    private final CurrentUser currentUser;
    private final StudentProfileRepository studentProfileRepository;

    public StudentAccessService(CurrentUser currentUser, StudentProfileRepository studentProfileRepository) {
        this.currentUser = currentUser;
        this.studentProfileRepository = studentProfileRepository;
    }

    public StudentProfile getCurrentStudent() {
        return studentProfileRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
    }
}
