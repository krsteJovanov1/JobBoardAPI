package com.example.jobboard.controller;

import com.example.jobboard.dto.ApplicationsByPostingReportDTO;
import com.example.jobboard.repository.ApplicationRepository;
import com.example.jobboard.repository.CandidateRepository;
import com.example.jobboard.repository.JobPostingRepository;
import com.example.jobboard.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Aggregated reporting endpoints")
public class ReportsController {

    private final ApplicationService applicationService;
    private final ApplicationRepository applicationRepository;
    private final CandidateRepository candidateRepository;
    private final JobPostingRepository postingRepository;

    // GET /reports/applications-by-posting
    @GetMapping("/applications-by-posting")
    @Operation(
        summary = "Applications per posting grouped by status",
        description = "Returns each posting with a row per status showing the count. " +
            "Useful for tracking the recruitment pipeline across all open roles."
    )
    @ApiResponse(responseCode = "200", description = "Report generated")
    public ResponseEntity<List<ApplicationsByPostingReportDTO>> applicationsByPosting() {
        return ResponseEntity.ok(applicationService.getApplicationsByPostingReport());
    }

    // GET /reports/summary
    @GetMapping("/summary")
    @Operation(
        summary = "Platform summary statistics",
        description = "Returns total active counts for postings, candidates, and applications."
    )
    @ApiResponse(responseCode = "200", description = "Summary generated")
    public ResponseEntity<Map<String, Long>> summary() {
        return ResponseEntity.ok(Map.of(
            "totalActivePostings",     postingRepository.countByDeletedAtIsNull(),
            "totalActiveCandidates",   candidateRepository.countByDeletedAtIsNull(),
            "totalActiveApplications", applicationRepository.countByDeletedAtIsNull()
        ));
    }
}
