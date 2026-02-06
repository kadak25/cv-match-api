package com.cvmatch.api.analysis;

import com.cvmatch.api.ai.AiClient;
import com.cvmatch.api.analysis.dto.AnalyzeRequest;
import com.cvmatch.api.analysis.dto.AnalyzeResponse;
import com.cvmatch.api.common.Uuid;
import com.cvmatch.api.cv.CvEntity;
import com.cvmatch.api.cv.CvService;
import com.cvmatch.api.security.AuthUser;
import com.cvmatch.api.user.UserEntity;
import com.cvmatch.api.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final AnalysisRepository analysisRepository;
    private final UserRepository userRepository;
    private final CvService cvService;
    private final SkillDictionary skillDictionary;
    private final MatchEngine matchEngine;
    private final AiClient aiClient; // ✅ EKLENDİ

    public AnalyzeResponse analyze(AuthUser auth, AnalyzeRequest req) {
        if (req == null) throw new IllegalArgumentException("Request is required");
        if (req.cvId() == null) throw new IllegalArgumentException("cvId is required");
        if (req.jobDescription() == null || req.jobDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("jobDescription is required");
        }

        UserEntity user = userRepository.findById(auth.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        CvEntity cv = cvService.getOwnedCv(auth, req.cvId());

        String cvText = safe(cv.getExtractedText());
        String jobText = req.jobDescription().trim();

        MatchEngine.MatchResult result = matchEngine.match(
                cvText,
                jobText,
                skillDictionary.skills()
        );

        // AI Suggest
        List<String> aiSuggestions;
        try {
            aiSuggestions = aiClient.suggest(cvText, jobText, safeList(result.missingSkills()));
            if (aiSuggestions.isEmpty()) {
                // fallback: matchEngine önerileri
                aiSuggestions = safeList(result.suggestions());
            }
        } catch (Exception e) {
            aiSuggestions = safeList(result.suggestions()); // fallback
        }

        AnalysisEntity a = new AnalysisEntity();
        a.setId(Uuid.newUuid());
        a.setUser(user);
        a.setCv(cv);
        a.setJobDescription(jobText);
        a.setMatchScore(result.score()); // 0..1
        a.setMissingSkills(String.join(",", safeList(result.missingSkills())));
        a.setSuggestions(String.join("\n", aiSuggestions));
        a.setCreatedAt(Instant.now());

        analysisRepository.save(a);

        return new AnalyzeResponse(
                a.getId(),
                cv.getId(),
                round2(a.getMatchScore() * 100.0),
                safeList(result.missingSkills()),
                aiSuggestions,
                a.getCreatedAt()
        );
    }

    public List<AnalysisSummary> latest(AuthUser auth) {
        return analysisRepository.findTop10ByUser_IdOrderByCreatedAtDesc(auth.getUserId()).stream()
                .map(a -> new AnalysisSummary(
                        a.getId(),
                        a.getCv().getId(),
                        round2(a.getMatchScore() * 100.0),
                        a.getCreatedAt(),
                        preview(a.getJobDescription()),
                        splitCsv(a.getMissingSkills())
                ))
                .toList();
    }

    private String preview(String s) {
        if (s == null) return "";
        String t = s.trim();
        return t.length() > 140 ? t.substring(0, 140) + "..." : t;
    }

    private List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) return List.of();
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(x -> !x.isBlank())
                .toList();
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private List<String> safeList(List<String> list) {
        return list == null ? List.of() : list;
    }

    public record AnalysisSummary(
            UUID analysisId,
            UUID cvId,
            double matchScorePercent,
            Instant createdAt,
            String jobPreview,
            List<String> missingSkills
    ) {}
}
