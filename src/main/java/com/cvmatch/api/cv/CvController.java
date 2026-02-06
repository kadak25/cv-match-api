package com.cvmatch.api.cv;

import com.cvmatch.api.cv.dto.CvUploadResponse;
import com.cvmatch.api.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cv")
@RequiredArgsConstructor
public class CvController {

    private final CvService cvService;

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public CvUploadResponse upload(
            @AuthenticationPrincipal AuthUser auth,
            @RequestPart("file") MultipartFile file
    ) {
        return cvService.upload(auth, file);
    }

    @GetMapping("/latest")
    public List<CvSummary> latest(@AuthenticationPrincipal AuthUser auth) {
        return cvService.latest(auth).stream()
                .map(c -> new CvSummary(c.getId(), c.getFilename(), c.getCreatedAt()))
                .toList();
    }

    @GetMapping("/{cvId}/text")
    public CvTextResponse text(
            @AuthenticationPrincipal AuthUser auth,
            @PathVariable UUID cvId
    ) {
        CvEntity cv = cvService.getOwnedCv(auth, cvId);
        String preview = cv.getExtractedText() == null ? "" : cv.getExtractedText();
        if (preview.length() > 1200) preview = preview.substring(0, 1200) + "...";
        return new CvTextResponse(cv.getId(), cv.getFilename(), preview);
    }

    public record CvSummary(UUID cvId, String filename, Instant createdAt) {}
    public record CvTextResponse(UUID cvId, String filename, String extractedTextPreview) {}
}
