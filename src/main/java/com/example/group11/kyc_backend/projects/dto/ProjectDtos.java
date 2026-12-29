package com.example.group11.kyc_backend.projects.dto;

import com.example.group11.kyc_backend.common.VerificationStatus;
import com.example.group11.kyc_backend.skills.dto.SkillDtos.SkillResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public final class ProjectDtos {
    private ProjectDtos() {
    }

    public record ProjectRequest(
            @NotBlank @Size(max = 150) String title,
            String description,
            @Size(max = 255) String techStack,
            List<Long> skillIds,
            @Size(max = 255) @Pattern(regexp = "^https?://.+$", message = "must be an http or https URL") String githubUrl,
            @Size(max = 255) @Pattern(regexp = "^https?://.+$", message = "must be an http or https URL") String liveUrl,
            LocalDate startDate,
            LocalDate endDate,
            @Size(max = 255) String teamMembers) {
    }

    public record ProjectResponse(
            Long id,
            String title,
            String description,
            String techStack,
            List<SkillResponse> skills,
            String githubUrl,
            String liveUrl,
            LocalDate startDate,
            LocalDate endDate,
            String teamMembers,
            VerificationStatus status) {
    }
}
