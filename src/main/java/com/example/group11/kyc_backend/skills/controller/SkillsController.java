package com.example.group11.kyc_backend.skills.controller;

import com.example.group11.kyc_backend.skills.dto.SkillDtos.AddSkillRequest;
import com.example.group11.kyc_backend.skills.dto.SkillDtos.SkillResponse;
import com.example.group11.kyc_backend.skills.dto.SkillDtos.StudentSkillResponse;
import com.example.group11.kyc_backend.skills.dto.SkillDtos.UpdateSkillRequest;
import com.example.group11.kyc_backend.skills.service.SkillService;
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
@RequestMapping("/api")
public class SkillsController {
    private final SkillService skillService;

    public SkillsController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping("/skills")
    public List<SkillResponse> listCatalog() {
        return skillService.listCatalog();
    }

    @GetMapping("/student/skills")
    public List<StudentSkillResponse> listMySkills() {
        return skillService.listMySkills();
    }

    @PostMapping("/student/skills")
    @ApiResponse(responseCode = "201", description = "Created")
    public ResponseEntity<StudentSkillResponse> addSkill(@Valid @RequestBody AddSkillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(skillService.addSkill(request));
    }

    @PutMapping("/student/skills/{id}")
    public StudentSkillResponse updateSkill(@PathVariable Long id, @Valid @RequestBody UpdateSkillRequest request) {
        return skillService.updateSkill(id, request);
    }

    @DeleteMapping("/student/skills/{id}")
    @ApiResponse(responseCode = "204", description = "Deleted")
    public ResponseEntity<Void> deleteSkill(@PathVariable Long id) {
        skillService.removeSkill(id);
        return ResponseEntity.noContent().build();
    }
}
