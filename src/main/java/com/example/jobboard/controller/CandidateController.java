package com.example.jobboard.controller;

import com.example.jobboard.dto.*;
import com.example.jobboard.service.ApplicationService;
import com.example.jobboard.service.CandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidates")
@RequiredArgsConstructor
@Tag(name = "Candidates", description = "Register and manage candidates")
public class CandidateController {

    private final CandidateService candidateService;
    private final ApplicationService applicationService;

    // POST /candidates
    @PostMapping
    @Operation(summary = "Register a new candidate")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Candidate created"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "409", description = "Email already registered"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<CandidateResponseDTO> createCandidate(
            @Valid @RequestBody CandidateRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(candidateService.createCandidate(dto));
    }

    // GET /candidates
    @GetMapping
    @Operation(summary = "Get all candidates (paginated)")
    public ResponseEntity<Page<CandidateResponseDTO>> getAllCandidates(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(candidateService.getAllCandidates(pageable));
    }

    // GET /candidates/{id}
    @GetMapping("/{id}")
    @Operation(summary = "Get candidate by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Candidate found"),
        @ApiResponse(responseCode = "404", description = "Candidate not found"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<CandidateResponseDTO> getCandidateById(
            @Parameter(description = "Candidate ID") @PathVariable Long id) {
        return ResponseEntity.ok(candidateService.getCandidateById(id));
    }

    // GET /candidates/search
    @GetMapping("/search")
    @Operation(summary = "Search candidates by name or email")
    public ResponseEntity<Page<CandidateResponseDTO>> searchCandidates(
            @Parameter(description = "Search keyword") @RequestParam String q,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(candidateService.searchCandidates(q, pageable));
    }

    // PUT /candidates/{id}
    @PutMapping("/{id}")
    @Operation(summary = "Update a candidate")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Candidate updated"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "404", description = "Candidate not found"),
        @ApiResponse(responseCode = "409", description = "Email already in use"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<CandidateResponseDTO> updateCandidate(
            @Parameter(description = "Candidate ID") @PathVariable Long id,
            @Valid @RequestBody CandidateRequestDTO dto) {
        return ResponseEntity.ok(candidateService.updateCandidate(id, dto));
    }

    // DELETE /candidates/{id}
    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a candidate")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Candidate deleted"),
        @ApiResponse(responseCode = "404", description = "Candidate not found"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<Void> deleteCandidate(
            @Parameter(description = "Candidate ID") @PathVariable Long id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }

    // GET /candidates/{id}/applications
    @GetMapping("/{id}/applications")
    @Operation(summary = "List all applications for a candidate",
        description = "Returns paginated list of all applications submitted by this candidate.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Applications retrieved"),
        @ApiResponse(responseCode = "404", description = "Candidate not found"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<Page<ApplicationResponseDTO>> getCandidateApplications(
            @Parameter(description = "Candidate ID") @PathVariable Long id,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(
            applicationService.getApplicationsByCandidate(id, pageable));
    }
}
