package com.cvmatch.api.analysis;

import com.cvmatch.api.analysis.dto.AnalyzeRequest;
import com.cvmatch.api.analysis.dto.AnalyzeResponse;
import com.cvmatch.api.security.AuthUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @PostMapping("/run")
    public AnalyzeResponse run(@AuthenticationPrincipal AuthUser auth,
                               @Valid @RequestBody AnalyzeRequest req) {
        return analysisService.analyze(auth, req);
    }

    @GetMapping("/latest")
    public List<AnalysisService.AnalysisSummary> latest(@AuthenticationPrincipal AuthUser auth) {
        return analysisService.latest(auth);
    }
}
