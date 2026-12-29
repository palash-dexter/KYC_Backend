package com.example.group11.kyc_backend.profile.dto;

import com.example.group11.kyc_backend.common.VerificationStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public final class ProfileDtos {
    private ProfileDtos() {
    }

    public record ProfileUpdateRequest(
            @Size(max = 15) String phone,
            @Size(max = 150) String college,
            @Size(max = 100) String course,
            @Min(1900) @Max(2200) Integer batchYear,
            String bio,
            @Size(max = 255) @Pattern(regexp = "^https?://.+$", message = "must be an http or https URL") String githubUrl,
            @Size(max = 255) @Pattern(regexp = "^https?://.+$", message = "must be an http or https URL") String linkedinUrl) {
    }

    public record ProfileResponse(
            Long id,
            Long userId,
            String phone,
            String college,
            String course,
            Integer batchYear,
            String bio,
            String githubUrl,
            String linkedinUrl,
            String photoKey) {
    }

    public record EducationRequest(
            @Digits(integer = 2, fraction = 2) @DecimalMin("0.00") @DecimalMax("10.00") BigDecimal cgpa,
            @Digits(integer = 3, fraction = 2) @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal tenthPercentage,
            @Digits(integer = 3, fraction = 2) @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal twelfthPercentage,
            @Size(max = 100) String board,
            @Min(1900) @Max(2200) Integer year) {
    }

    public record EducationResponse(
            Long id,
            BigDecimal cgpa,
            BigDecimal tenthPercentage,
            BigDecimal twelfthPercentage,
            String board,
            Integer year,
            VerificationStatus status) {
    }

    public record FeedbackRequest(
            @Size(max = 255) @Pattern(regexp = "^https?://.+$", message = "must be an http or https URL") String linkUrl,
            @Size(max = 255) @Pattern(regexp = "^https?://.+$", message = "must be an http or https URL") String profileUrl,
            String notes) {
    }

    public record FeedbackResponse(Long id, String linkUrl, String profileUrl, String notes) {
    }

    public record DashboardResponse(int profileCompletionPercent, long pendingCount, long verifiedCount, long rejectedCount) {
    }
}
