package com.example.group11.kyc_backend.projects.service;

import com.example.group11.kyc_backend.common.ItemType;
import com.example.group11.kyc_backend.common.VerifiableItemService;
import com.example.group11.kyc_backend.common.VerificationStatus;
import com.example.group11.kyc_backend.exception.BadRequestException;
import com.example.group11.kyc_backend.exception.ResourceNotFoundException;
import com.example.group11.kyc_backend.profile.entity.StudentProfile;
import com.example.group11.kyc_backend.profile.service.StudentAccessService;
import com.example.group11.kyc_backend.projects.dto.ProjectDtos.ProjectRequest;
import com.example.group11.kyc_backend.projects.dto.ProjectDtos.ProjectResponse;
import com.example.group11.kyc_backend.projects.entity.Project;
import com.example.group11.kyc_backend.projects.repository.ProjectRepository;
import com.example.group11.kyc_backend.skills.dto.SkillDtos.SkillResponse;
import com.example.group11.kyc_backend.skills.entity.Skill;
import com.example.group11.kyc_backend.skills.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectService implements VerifiableItemService {
    private final ProjectRepository projectRepository;
    private final SkillRepository skillRepository;
    private final StudentAccessService studentAccessService;

    public ProjectService(
            ProjectRepository projectRepository,
            SkillRepository skillRepository,
            StudentAccessService studentAccessService) {
        this.projectRepository = projectRepository;
        this.skillRepository = skillRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        StudentProfile student = studentAccessService.getCurrentStudent();
        Project project = new Project();
        project.setStudent(student);
        applyRequest(project, request);
        return toResponse(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> listMine() {
        Long studentId = studentAccessService.getCurrentStudent().getId();
        return projectRepository.findAllByStudent_IdOrderByIdDesc(studentId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse get(Long id) {
        Long studentId = studentAccessService.getCurrentStudent().getId();
        return toResponse(findOwnedProject(id, studentId));
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        Long studentId = studentAccessService.getCurrentStudent().getId();
        Project project = findOwnedProject(id, studentId);
        applyRequest(project, request);
        project.setStatus(VerificationStatus.PENDING);
        return toResponse(project);
    }

    @Transactional
    public void delete(Long id) {
        Long studentId = studentAccessService.getCurrentStudent().getId();
        projectRepository.delete(findOwnedProject(id, studentId));
    }

    @Override
    public ItemType supportedType() {
        return ItemType.PROJECT;
    }

    @Override
    @Transactional(readOnly = true)
    public Long getOwnerStudentId(Long itemId) {
        return findProject(itemId).getStudent().getId();
    }

    @Override
    @Transactional
    public void updateVerificationStatus(Long itemId, VerificationStatus status) {
        findProject(itemId).setStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public Object getItemSummary(Long itemId) {
        return toResponse(findProject(itemId));
    }

    private void applyRequest(Project project, ProjectRequest request) {
        if (request.startDate() != null && request.endDate() != null && request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("endDate must not be before startDate");
        }
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setTechStack(request.techStack());
        project.setSkills(resolveSkills(request.skillIds()));
        project.setGithubUrl(request.githubUrl());
        project.setLiveUrl(request.liveUrl());
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
        project.setTeamMembers(request.teamMembers());
    }

    private Set<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new LinkedHashSet<>();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        List<Skill> skills = skillRepository.findAllById(uniqueIds);
        if (skills.size() != uniqueIds.size()) {
            throw new BadRequestException("One or more selected skills do not exist");
        }
        return new LinkedHashSet<>(skills);
    }

    private Project findOwnedProject(Long id, Long studentId) {
        return projectRepository.findByIdAndStudent_Id(id, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private Project findProject(Long id) {
        return projectRepository.findWithSkillsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private ProjectResponse toResponse(Project project) {
        List<SkillResponse> skills = project.getSkills().stream()
                .sorted(Comparator.comparing(Skill::getName, String.CASE_INSENSITIVE_ORDER))
                .map(skill -> new SkillResponse(skill.getId(), skill.getName(), skill.getCategory()))
                .toList();
        return new ProjectResponse(project.getId(), project.getTitle(), project.getDescription(), project.getTechStack(),
                skills, project.getGithubUrl(), project.getLiveUrl(), project.getStartDate(), project.getEndDate(),
                project.getTeamMembers(), project.getStatus());
    }
}
