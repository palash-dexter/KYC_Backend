package com.example.group11.kyc_backend.skills.service;

import com.example.group11.kyc_backend.common.ItemType;
import com.example.group11.kyc_backend.common.VerifiableItemService;
import com.example.group11.kyc_backend.common.VerificationStatus;
import com.example.group11.kyc_backend.exception.DuplicateResourceException;
import com.example.group11.kyc_backend.exception.ResourceNotFoundException;
import com.example.group11.kyc_backend.profile.entity.StudentProfile;
import com.example.group11.kyc_backend.profile.service.StudentAccessService;
import com.example.group11.kyc_backend.skills.dto.SkillDtos.AddSkillRequest;
import com.example.group11.kyc_backend.skills.dto.SkillDtos.SkillResponse;
import com.example.group11.kyc_backend.skills.dto.SkillDtos.StudentSkillResponse;
import com.example.group11.kyc_backend.skills.dto.SkillDtos.UpdateSkillRequest;
import com.example.group11.kyc_backend.skills.entity.Skill;
import com.example.group11.kyc_backend.skills.entity.StudentSkill;
import com.example.group11.kyc_backend.skills.repository.SkillRepository;
import com.example.group11.kyc_backend.skills.repository.StudentSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SkillService implements VerifiableItemService {
    private final SkillRepository skillRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final StudentAccessService studentAccessService;

    public SkillService(
            SkillRepository skillRepository,
            StudentSkillRepository studentSkillRepository,
            StudentAccessService studentAccessService) {
        this.skillRepository = skillRepository;
        this.studentSkillRepository = studentSkillRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional(readOnly = true)
    public List<SkillResponse> listCatalog() {
        return skillRepository.findAllByOrderByNameAsc().stream().map(this::toSkillResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StudentSkillResponse> listMySkills() {
        Long studentId = studentAccessService.getCurrentStudent().getId();
        return studentSkillRepository.findAllByStudent_IdOrderByIdDesc(studentId).stream()
                .map(this::toStudentSkillResponse)
                .toList();
    }

    @Transactional
    public StudentSkillResponse addSkill(AddSkillRequest request) {
        StudentProfile student = studentAccessService.getCurrentStudent();
        Skill skill = skillRepository.findById(request.skillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
        if (studentSkillRepository.findByStudent_IdAndSkill_Id(student.getId(), skill.getId()).isPresent()) {
            throw new DuplicateResourceException("Student already has this skill");
        }

        StudentSkill studentSkill = new StudentSkill(student, skill, request.level());
        return toStudentSkillResponse(studentSkillRepository.saveAndFlush(studentSkill));
    }

    @Transactional
    public StudentSkillResponse updateSkill(Long id, UpdateSkillRequest request) {
        Long studentId = studentAccessService.getCurrentStudent().getId();
        StudentSkill studentSkill = findOwnedSkill(id, studentId);
        studentSkill.setLevel(request.level());
        studentSkill.setStatus(VerificationStatus.PENDING);
        return toStudentSkillResponse(studentSkill);
    }

    @Transactional
    public void removeSkill(Long id) {
        Long studentId = studentAccessService.getCurrentStudent().getId();
        studentSkillRepository.delete(findOwnedSkill(id, studentId));
    }

    @Override
    public ItemType supportedType() {
        return ItemType.SKILL;
    }

    @Override
    @Transactional(readOnly = true)
    public Long getOwnerStudentId(Long itemId) {
        return findStudentSkill(itemId).getStudent().getId();
    }

    @Override
    @Transactional
    public void updateVerificationStatus(Long itemId, VerificationStatus status) {
        findStudentSkill(itemId).setStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public Object getItemSummary(Long itemId) {
        return toStudentSkillResponse(findStudentSkill(itemId));
    }

    private StudentSkill findOwnedSkill(Long id, Long studentId) {
        return studentSkillRepository.findByIdAndStudent_Id(id, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student skill not found"));
    }

    private StudentSkill findStudentSkill(Long id) {
        return studentSkillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student skill not found"));
    }

    private SkillResponse toSkillResponse(Skill skill) {
        return new SkillResponse(skill.getId(), skill.getName(), skill.getCategory());
    }

    private StudentSkillResponse toStudentSkillResponse(StudentSkill studentSkill) {
        Skill skill = studentSkill.getSkill();
        return new StudentSkillResponse(studentSkill.getId(), skill.getId(), skill.getName(), skill.getCategory(),
                studentSkill.getLevel(), studentSkill.getStatus());
    }
}
