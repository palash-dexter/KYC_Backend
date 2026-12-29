package com.example.group11.kyc_backend.skills.service;

import com.example.group11.kyc_backend.skills.entity.Skill;
import com.example.group11.kyc_backend.skills.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SkillCatalogSeeder implements CommandLineRunner {
    private final SkillRepository skillRepository;

    public SkillCatalogSeeder(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        List<Skill> defaults = List.of(
                new Skill("C", "LANGUAGE"),
                new Skill("C++", "LANGUAGE"),
                new Skill("CSS", "LANGUAGE"),
                new Skill("Docker", "TOOL"),
                new Skill("Git", "TOOL"),
                new Skill("HTML", "LANGUAGE"),
                new Skill("Java", "LANGUAGE"),
                new Skill("JavaScript", "LANGUAGE"),
                new Skill("Python", "LANGUAGE"),
                new Skill("React", "FRAMEWORK"),
                new Skill("SQL", "LANGUAGE"),
                new Skill("Spring Boot", "FRAMEWORK"),
                new Skill("TypeScript", "LANGUAGE")
        );
        List<Skill> missing = defaults.stream()
                .filter(skill -> skillRepository.findByNameIgnoreCase(skill.getName()).isEmpty())
                .toList();
        skillRepository.saveAll(missing);
    }
}
