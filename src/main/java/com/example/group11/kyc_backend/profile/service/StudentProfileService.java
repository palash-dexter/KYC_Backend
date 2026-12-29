package com.example.group11.kyc_backend.profile.service;

import com.example.group11.kyc_backend.common.VerificationStatus;
import com.example.group11.kyc_backend.exception.BadRequestException;
import com.example.group11.kyc_backend.exception.ResourceNotFoundException;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.DashboardResponse;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.FeedbackRequest;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.FeedbackResponse;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.ProfileResponse;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.ProfileUpdateRequest;
import com.example.group11.kyc_backend.profile.entity.Education;
import com.example.group11.kyc_backend.profile.entity.Feedback;
import com.example.group11.kyc_backend.profile.entity.StudentProfile;
import com.example.group11.kyc_backend.profile.repository.EducationRepository;
import com.example.group11.kyc_backend.profile.repository.FeedbackRepository;
import com.example.group11.kyc_backend.profile.repository.StudentProfileRepository;
import com.example.group11.kyc_backend.projects.repository.ProjectRepository;
import com.example.group11.kyc_backend.skills.repository.StudentSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentProfileService {
    private final StudentProfileRepository studentProfileRepository;
    private final FeedbackRepository feedbackRepository;
    private final EducationRepository educationRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final ProjectRepository projectRepository;
    private final StudentAccessService studentAccessService;

    public StudentProfileService(
            StudentProfileRepository studentProfileRepository,
            FeedbackRepository feedbackRepository,
            EducationRepository educationRepository,
            StudentSkillRepository studentSkillRepository,
            ProjectRepository projectRepository,
            StudentAccessService studentAccessService) {
        this.studentProfileRepository = studentProfileRepository;
        this.feedbackRepository = feedbackRepository;
        this.educationRepository = educationRepository;
        this.studentSkillRepository = studentSkillRepository;
        this.projectRepository = projectRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile() {
        return toResponse(studentAccessService.getCurrentStudent());
    }

    @Transactional
    public ProfileResponse updateProfile(ProfileUpdateRequest request) {
        StudentProfile student = studentAccessService.getCurrentStudent();
        student.setPhone(request.phone());
        student.setCollege(request.college());
        student.setCourse(request.course());
        student.setBatchYear(request.batchYear());
        student.setBio(request.bio());
        student.setGithubUrl(request.githubUrl());
        student.setLinkedinUrl(request.linkedinUrl());
        return toResponse(studentProfileRepository.save(student));
    }

    @Transactional(readOnly = true)
    public List<FeedbackResponse> listFeedback() {
        Long studentId = studentAccessService.getCurrentStudent().getId();
        return feedbackRepository.findAllByStudent_IdOrderByIdDesc(studentId).stream()
                .map(this::toFeedbackResponse)
                .toList();
    }

    @Transactional
    public FeedbackResponse addFeedback(FeedbackRequest request) {
        if (isBlank(request.linkUrl()) && isBlank(request.profileUrl()) && isBlank(request.notes())) {
            throw new BadRequestException("Provide a link, profile URL, or note");
        }
        Feedback feedback = new Feedback();
        feedback.setStudent(studentAccessService.getCurrentStudent());
        feedback.setLinkUrl(request.linkUrl());
        feedback.setProfileUrl(request.profileUrl());
        feedback.setNotes(request.notes());
        return toFeedbackResponse(feedbackRepository.save(feedback));
    }

    @Transactional
    public void deleteFeedback(Long id) {
        Long studentId = studentAccessService.getCurrentStudent().getId();
        Feedback feedback = feedbackRepository.findByIdAndStudent_Id(id, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback entry not found"));
        feedbackRepository.delete(feedback);
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        StudentProfile student = studentAccessService.getCurrentStudent();
        Long studentId = student.getId();

        long pending = count(studentId, VerificationStatus.PENDING);
        long verified = count(studentId, VerificationStatus.VERIFIED);
        long rejected = count(studentId, VerificationStatus.REJECTED);
        return new DashboardResponse(completionPercent(student), pending, verified, rejected);
    }

    private long count(Long studentId, VerificationStatus status) {
        return educationRepository.countByStudent_IdAndStatus(studentId, status)
                + studentSkillRepository.countByStudent_IdAndStatus(studentId, status)
                + projectRepository.countByStudent_IdAndStatus(studentId, status);
    }

    private int completionPercent(StudentProfile student) {
        int completed = present(student.getPhone())
                + present(student.getCollege())
                + present(student.getCourse())
                + (student.getBatchYear() == null ? 0 : 1)
                + present(student.getBio())
                + present(student.getGithubUrl())
                + present(student.getLinkedinUrl());
        Education education = educationRepository.findByStudent_Id(student.getId()).orElse(null);
        if (education != null) {
            completed += education.getCgpa() == null ? 0 : 1;
            completed += education.getTenthPercentage() == null ? 0 : 1;
            completed += education.getTwelfthPercentage() == null ? 0 : 1;
        }
        return completed * 10;
    }

    private int present(String value) {
        return isBlank(value) ? 0 : 1;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private ProfileResponse toResponse(StudentProfile student) {
        return new ProfileResponse(student.getId(), student.getUserId(), student.getPhone(), student.getCollege(),
                student.getCourse(), student.getBatchYear(), student.getBio(), student.getGithubUrl(),
                student.getLinkedinUrl(), student.getPhotoKey());
    }

    private FeedbackResponse toFeedbackResponse(Feedback feedback) {
        return new FeedbackResponse(feedback.getId(), feedback.getLinkUrl(), feedback.getProfileUrl(), feedback.getNotes());
    }
}
