package com.cvmatch.api.dashboard;

import com.cvmatch.api.analysis.AnalysisService;
import com.cvmatch.api.cv.CvController;
import com.cvmatch.api.cv.CvService;
import com.cvmatch.api.security.AuthUser;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final CvService cvService;
    private final AnalysisService analysisService;

    public DashboardController(CvService cvService, AnalysisService analysisService) {
        this.cvService = cvService;
        this.analysisService = analysisService;
    }

    @GetMapping
    public DashboardResponse get(Authentication authentication) {
        AuthUser auth = (AuthUser) authentication;

        List<CvController.CvSummary> cvs = cvService.latest(auth).stream()
                .map(c -> new CvController.CvSummary(c.getId(), c.getFilename(), c.getCreatedAt()))
                .toList();

        List<AnalysisService.AnalysisSummary> analyses = analysisService.latest(auth);

        return new DashboardResponse(cvs, analyses);
    }

    public record DashboardResponse(
            List<CvController.CvSummary> latestCvs,
            List<AnalysisService.AnalysisSummary> latestAnalyses
    ) {}
}
