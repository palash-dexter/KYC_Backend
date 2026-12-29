package com.example.group11.kyc_backend.skills.dto;

import com.example.group11.kyc_backend.common.SkillLevel;
import com.example.group11.kyc_backend.common.VerificationStatus;
import jakarta.validation.constraints.NotNull;

public final class SkillDtos {
    private SkillDtos() {
    }

    public record SkillResponse(Long id, String name, String category) {
    }

    public record AddSkillRequest(@NotNull Long skillId, @NotNull SkillLevel level) {
    }

    public record UpdateSkillRequest(@NotNull SkillLevel level) {
    }

    public record StudentSkillResponse(
            Long id,
            Long skillId,
            String name,
            String category,
            SkillLevel level,
            VerificationStatus status) {
    }
}
