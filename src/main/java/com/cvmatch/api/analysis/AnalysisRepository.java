package com.cvmatch.api.analysis;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnalysisRepository extends JpaRepository<AnalysisEntity, UUID> {
    List<AnalysisEntity> findTop10ByUser_IdOrderByCreatedAtDesc(UUID userId);
}
