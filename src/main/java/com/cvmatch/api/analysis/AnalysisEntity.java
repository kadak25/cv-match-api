package com.cvmatch.api.analysis;

import com.cvmatch.api.cv.CvEntity;
import com.cvmatch.api.user.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "analyses")
public class AnalysisEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cv_id", nullable = false)
    private CvEntity cv;

    @Column(name = "job_description", nullable = false, columnDefinition = "text")
    private String jobDescription;

    @Column(name = "match_score", nullable = false)
    private double matchScore;

    @Column(name = "missing_skills", nullable = false, columnDefinition = "text")
    private String missingSkills;

    @Column(name = "suggestions", nullable = false, columnDefinition = "text")
    private String suggestions;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
