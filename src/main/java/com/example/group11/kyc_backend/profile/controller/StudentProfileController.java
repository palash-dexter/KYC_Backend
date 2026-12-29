package com.example.group11.kyc_backend.profile.controller;

import com.example.group11.kyc_backend.profile.dto.ProfileDtos.DashboardResponse;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.EducationRequest;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.EducationResponse;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.FeedbackRequest;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.FeedbackResponse;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.ProfileResponse;
import com.example.group11.kyc_backend.profile.dto.ProfileDtos.ProfileUpdateRequest;
import com.example.group11.kyc_backend.profile.service.EducationService;
import com.example.group11.kyc_backend.profile.service.StudentProfileService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentProfileController {
    private final StudentProfileService studentProfileService;
    private final EducationService educationService;

    public StudentProfileController(StudentProfileService studentProfileService, EducationService educationService) {
        this.studentProfileService = studentProfileService;
        this.educationService = educationService;
    }

    @GetMapping("/profile")
    public ProfileResponse getProfile() {
        return studentProfileService.getProfile();
    }

    @PutMapping("/profile")
    public ProfileResponse updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return studentProfileService.updateProfile(request);
    }

    @GetMapping("/education")
    public EducationResponse getEducation() {
        return educationService.getEducation();
    }

    @PutMapping("/education")
    public EducationResponse saveEducation(@Valid @RequestBody EducationRequest request) {
        return educationService.saveEducation(request);
    }

    @GetMapping("/feedback")
    public List<FeedbackResponse> listFeedback() {
        return studentProfileService.listFeedback();
    }

    @PostMapping("/feedback")
    @ApiResponse(responseCode = "201", description = "Created")
    public ResponseEntity<FeedbackResponse> addFeedback(@Valid @RequestBody FeedbackRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentProfileService.addFeedback(request));
    }

    @DeleteMapping("/feedback/{id}")
    @ApiResponse(responseCode = "204", description = "Deleted")
    public ResponseEntity<Void> deleteFeedback(@PathVariable Long id) {
        studentProfileService.deleteFeedback(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return studentProfileService.getDashboard();
    }
}
