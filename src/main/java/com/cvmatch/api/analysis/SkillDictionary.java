package com.cvmatch.api.analysis;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SkillDictionary {
    public List<String> skills() {
        return List.of(
                "java", "spring", "spring boot", "hibernate", "jpa", "sql", "postgresql",
                "rest", "jwt", "oauth", "docker", "kubernetes", "aws", "gcp",
                "react", "typescript", "javascript", "html", "css",
                "git", "ci/cd", "testing", "junit", "mockito",
                "microservices", "redis", "kafka"
        );
    }
}
