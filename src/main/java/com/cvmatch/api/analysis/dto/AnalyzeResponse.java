package com.cvmatch.api.analysis.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AnalyzeResponse(
        UUID analysisId,
        UUID cvId,
        double matchScore,              // percent
        List<String> missingSkills,
        List<String> suggestions,
        Instant createdAt
) {}
