package com.example.group11.kyc_backend;

import com.example.group11.kyc_backend.common.VerificationStatus;
import com.example.group11.kyc_backend.profile.entity.Education;
import com.example.group11.kyc_backend.profile.entity.Feedback;
import com.example.group11.kyc_backend.profile.entity.StudentProfile;
import com.example.group11.kyc_backend.profile.repository.EducationRepository;
import com.example.group11.kyc_backend.profile.repository.FeedbackRepository;
import com.example.group11.kyc_backend.profile.repository.StudentProfileRepository;
import com.example.group11.kyc_backend.projects.entity.Project;
import com.example.group11.kyc_backend.projects.repository.ProjectRepository;
import com.example.group11.kyc_backend.skills.entity.Skill;
import com.example.group11.kyc_backend.skills.entity.StudentSkill;
import com.example.group11.kyc_backend.skills.repository.SkillRepository;
import com.example.group11.kyc_backend.skills.repository.StudentSkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:kyc_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
class KycBackendApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private EducationRepository educationRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private StudentSkillRepository studentSkillRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @BeforeEach
    void setUp() {
        projectRepository.deleteAll();
        studentSkillRepository.deleteAll();
        feedbackRepository.deleteAll();
        educationRepository.deleteAll();
        studentProfileRepository.deleteAll();
        studentProfileRepository.saveAll(List.of(new StudentProfile(12L), new StudentProfile(13L)));
    }

    @Test
    @Transactional
    void studentModulesRequireIdentityAndProtectOwnedResources() throws Exception {
        mockMvc.perform(get("/api/skills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name", not(isEmptyOrNullString())));

        mockMvc.perform(get("/api/student/profile"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/student/profile").header("X-User-Id", "not-a-number"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/student/profile").header("X-User-Id", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(12));

        mockMvc.perform(put("/api/student/profile")
                        .header("X-User-Id", "12")
                        .contentType("application/json")
                        .content("""
                                {"phone": "9999999999", "college": "ABC College", "course": "B.Tech CSE",
                                 "batchYear": 2027, "bio": "CS student",
                                 "githubUrl": "https://github.com/student",
                                 "linkedinUrl": "https://linkedin.com/in/student"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.college").value("ABC College"));

        mockMvc.perform(put("/api/student/education")
                        .header("X-User-Id", "12")
                        .contentType("application/json")
                        .content("""
                                {"cgpa": 8.5, "tenthPercentage": 91.25, "twelfthPercentage": 88.5,
                                 "board": "State Board", "year": 2024}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
        mockMvc.perform(get("/api/student/education").header("X-User-Id", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cgpa").value(8.5));

        String feedbackResponse = mockMvc.perform(post("/api/student/feedback")
                        .header("X-User-Id", "12")
                        .contentType("application/json")
                        .content("""
                                {"linkUrl": "https://example.com/feedback", "notes": "Course feedback"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Matcher feedbackIdMatcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(feedbackResponse);
        assertTrue(feedbackIdMatcher.find());
        long feedbackId = Long.parseLong(feedbackIdMatcher.group(1));
        mockMvc.perform(get("/api/student/feedback").header("X-User-Id", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(delete("/api/student/feedback/{id}", feedbackId).header("X-User-Id", "13"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/student/feedback/{id}", feedbackId).header("X-User-Id", "12"))
                .andExpect(status().isNoContent());

        Skill skill = skillRepository.findAllByOrderByNameAsc().get(0);
        String skillRequest = """
                {"skillId": %d, "level": "ADVANCED"}
                """.formatted(skill.getId());
        String studentSkillResponse = mockMvc.perform(post("/api/student/skills")
                        .header("X-User-Id", "12")
                        .contentType("application/json")
                        .content(skillRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        Matcher studentSkillIdMatcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(studentSkillResponse);
        assertTrue(studentSkillIdMatcher.find());
        long studentSkillId = Long.parseLong(studentSkillIdMatcher.group(1));
        mockMvc.perform(get("/api/student/skills").header("X-User-Id", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        StudentSkill studentSkill = studentSkillRepository.findById(studentSkillId).orElseThrow();
        studentSkill.setStatus(VerificationStatus.VERIFIED);
        studentSkillRepository.saveAndFlush(studentSkill);
        mockMvc.perform(put("/api/student/skills/{id}", studentSkillId)
                        .header("X-User-Id", "12")
                        .contentType("application/json")
                        .content("{\"level\":\"INTERMEDIATE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));

        mockMvc.perform(post("/api/student/skills")
                        .header("X-User-Id", "12")
                        .contentType("application/json")
                        .content(skillRequest))
                .andExpect(status().isConflict());

        String projectRequest = """
                {
                  "title": "KYC Portal",
                  "description": "Portfolio platform",
                  "skillIds": [%d],
                  "startDate": "2026-08-01",
                  "endDate": "2026-11-30"
                }
                """.formatted(skill.getId());
        mockMvc.perform(post("/api/student/projects")
                        .header("X-User-Id", "12")
                        .contentType("application/json")
                        .content("""
                                {"title":"Invalid dates","startDate":"2026-11-30","endDate":"2026-08-01"}
                                """))
                .andExpect(status().isBadRequest());
        String projectResponse = mockMvc.perform(post("/api/student/projects")
                        .header("X-User-Id", "12")
                        .contentType("application/json")
                        .content(projectRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.skills[0].id").value(skill.getId()))
                .andReturn().getResponse().getContentAsString();
        mockMvc.perform(get("/api/student/dashboard").header("X-User-Id", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileCompletionPercent").value(100))
                .andExpect(jsonPath("$.pendingCount").value(3));
        Matcher projectIdMatcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(projectResponse);
        assertTrue(projectIdMatcher.find());
        long projectId = Long.parseLong(projectIdMatcher.group(1));
        mockMvc.perform(get("/api/student/projects").header("X-User-Id", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/student/projects/{id}", projectId)
                        .header("X-User-Id", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId));

        Project project = projectRepository.findById(projectId).orElseThrow();
        project.setStatus(VerificationStatus.VERIFIED);
        projectRepository.saveAndFlush(project);

        mockMvc.perform(put("/api/student/projects/{id}", projectId)
                        .header("X-User-Id", "12")
                        .contentType("application/json")
                        .content(projectRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));

        mockMvc.perform(get("/api/student/projects/{id}", projectId)
                        .header("X-User-Id", "13"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/student/skills/{id}", studentSkillId)
                        .header("X-User-Id", "12"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/student/skills").header("X-User-Id", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(delete("/api/student/projects/{id}", projectId)
                        .header("X-User-Id", "12"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/student/projects").header("X-User-Id", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/student/projects'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/student/projects/{id}'].delete.responses['204']").exists());
    }
}
