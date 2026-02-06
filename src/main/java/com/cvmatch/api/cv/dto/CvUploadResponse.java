package com.cvmatch.api.cv.dto;

import java.time.Instant;
import java.util.UUID;

public record CvUploadResponse(
        UUID cvId,
        String filename,
        Instant createdAt
) {}
