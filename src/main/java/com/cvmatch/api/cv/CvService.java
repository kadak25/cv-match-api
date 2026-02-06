package com.cvmatch.api.cv;

import com.cvmatch.api.common.Uuid;
import com.cvmatch.api.cv.dto.CvUploadResponse;
import com.cvmatch.api.security.AuthUser;
import com.cvmatch.api.user.UserEntity;
import com.cvmatch.api.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CvService {

    private final CvRepository cvRepository;
    private final UserRepository userRepository;
    private final TextExtractionService textExtractionService;

    public CvUploadResponse upload(AuthUser auth, MultipartFile file) {
        if (auth == null) throw new AccessDeniedException("Unauthorized");
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("File is required");

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (Exception e) {
            throw new IllegalArgumentException("Could not read file", e);
        }

        String extracted = textExtractionService.extract(file.getContentType(), bytes);
        if (extracted == null || extracted.trim().isEmpty()) {
            throw new IllegalArgumentException("No text extracted from CV. Try another PDF/DOCX.");
        }

        UserEntity user = userRepository.findById(auth.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        CvEntity cv = new CvEntity();
        cv.setId(Uuid.newUuid());
        cv.setUser(user);
        cv.setFilename(file.getOriginalFilename() == null ? "cv" : file.getOriginalFilename());
        cv.setContentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
        cv.setFileBytes(bytes);
        cv.setExtractedText(extracted);
        cv.setCreatedAt(Instant.now());

        cvRepository.save(cv);

        return new CvUploadResponse(cv.getId(), cv.getFilename(), cv.getCreatedAt());
    }

    public List<CvEntity> latest(AuthUser auth) {
        if (auth == null) throw new AccessDeniedException("Unauthorized");
        return cvRepository.findTop10ByUser_IdOrderByCreatedAtDesc(auth.getUserId());
    }

    public CvEntity getOwnedCv(AuthUser auth, UUID cvId) {
        if (auth == null) throw new AccessDeniedException("Unauthorized");
        if (cvId == null) throw new IllegalArgumentException("cvId is required");

        CvEntity cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new IllegalArgumentException("CV not found"));

        if (cv.getUser() == null || cv.getUser().getId() == null || !cv.getUser().getId().equals(auth.getUserId())) {
            throw new AccessDeniedException("Not allowed");
        }

        return cv;
    }
}
