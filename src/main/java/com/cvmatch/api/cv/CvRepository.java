package com.cvmatch.api.cv;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CvRepository extends JpaRepository<CvEntity, UUID> {
    List<CvEntity> findTop10ByUser_IdOrderByCreatedAtDesc(UUID userId);
}
