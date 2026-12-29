package com.example.group11.kyc_backend.profile.service;

import com.example.group11.kyc_backend.common.ItemType;
import com.example.group11.kyc_backend.common.VerifiableItemService;
import com.example.group11.kyc_backend.common.VerificationStatus;
import com.example.group11.kyc_backend.exception.ResourceNotFoundException;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.EducationRequest;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.EducationResponse;
import com.example.group11.kyc_backend.profile.entity.Education;
import com.example.group11.kyc_backend.profile.entity.StudentProfile;
import com.example.group11.kyc_backend.profile.repository.EducationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EducationService implements VerifiableItemService {
    private final EducationRepository educationRepository;
    private final StudentAccessService studentAccessService;

    public EducationService(EducationRepository educationRepository, StudentAccessService studentAccessService) {
        this.educationRepository = educationRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional(readOnly = true)
    public EducationResponse getEducation() {
        StudentProfile student = studentAccessService.getCurrentStudent();
        return educationRepository.findByStudent_Id(student.getId())
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Education details not found"));
    }

    @Transactional
    public EducationResponse saveEducation(EducationRequest request) {
        StudentProfile student = studentAccessService.getCurrentStudent();
        Education education = educationRepository.findByStudent_Id(student.getId())
                .orElseGet(() -> {
                    Education created = new Education();
                    created.setStudent(student);
                    return created;
                });
        education.setCgpa(request.cgpa());
        education.setTenthPercentage(request.tenthPercentage());
        education.setTwelfthPercentage(request.twelfthPercentage());
        education.setBoard(request.board());
        education.setYear(request.year());
        education.setStatus(VerificationStatus.PENDING);
        return toResponse(educationRepository.save(education));
    }

    @Override
    public ItemType supportedType() {
        return ItemType.EDUCATION;
    }

    @Override
    @Transactional(readOnly = true)
    public Long getOwnerStudentId(Long itemId) {
        return findEducation(itemId).getStudent().getId();
    }

    @Override
    @Transactional
    public void updateVerificationStatus(Long itemId, VerificationStatus status) {
        findEducation(itemId).setStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public Object getItemSummary(Long itemId) {
        return toResponse(findEducation(itemId));
    }

    private Education findEducation(Long itemId) {
        return educationRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Education details not found"));
    }

    private EducationResponse toResponse(Education education) {
        return new EducationResponse(
                education.getId(),
                education.getCgpa(),
                education.getTenthPercentage(),
                education.getTwelfthPercentage(),
                education.getBoard(),
                education.getYear(),
                education.getStatus());
    }
}
