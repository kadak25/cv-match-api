package com.cvmatch.api.ai;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class SkillExtractor {

    // MVP: genişletilebilir
    private static final List<String> SKILLS = List.of(
            "java", "spring", "spring boot", "hibernate", "jpa",
            "postgresql", "sql",
            "jwt", "oauth2", "spring security",
            "rest", "api",
            "react", "typescript", "javascript",
            "docker", "kubernetes",
            "junit", "mockito", "testing"
    );

    public List<String> extractMissing(String cvText, String jobText) {
        String cv = normalize(cvText);
        String job = normalize(jobText);

        Set<String> jobSkills = new LinkedHashSet<>();
        for (String s : SKILLS) {
            if (containsWhole(job, s)) jobSkills.add(s);
        }

        List<String> missing = new ArrayList<>();
        for (String s : jobSkills) {
            if (!containsWhole(cv, s)) missing.add(s);
        }
        return missing;
    }

    private String normalize(String s) {
        return (s == null ? "" : s).toLowerCase(Locale.ROOT);
    }

    private boolean containsWhole(String text, String term) {
        String escaped = Pattern.quote(term.toLowerCase(Locale.ROOT));
        Pattern p = Pattern.compile("(^|\\W)" + escaped + "($|\\W)");
        return p.matcher(text).find();
    }
}
