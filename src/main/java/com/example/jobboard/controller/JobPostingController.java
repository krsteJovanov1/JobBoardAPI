package com.example.jobboard.controller;

import com.example.jobboard.dto.*;
import com.example.jobboard.enums.PostingStatus;
import com.example.jobboard.enums.Seniority;
import com.example.jobboard.service.ApplicationService;
import com.example.jobboard.service.JobPostingService;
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

import java.util.List;

@RestController
@RequestMapping("/api/postings")
@RequiredArgsConstructor
@Tag(name = "Job Postings", description = "Create and manage job postings")
public class JobPostingController {

    private final JobPostingService postingService;
    private final ApplicationService applicationService;

    // 1. POST /postings
    @PostMapping
    @Operation(summary = "Publish a new job posting")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Posting created"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<JobPostingResponseDTO> createPosting(
            @Valid @RequestBody JobPostingRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(postingService.createPosting(dto));
    }

    // 2. GET /postings/{id}
    @GetMapping("/{id}")
    @Operation(summary = "Get a job posting by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Posting found"),
        @ApiResponse(responseCode = "404", description = "Posting not found"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<JobPostingResponseDTO> getPostingById(
            @Parameter(description = "Posting ID") @PathVariable Long id) {
        return ResponseEntity.ok(postingService.getPostingById(id));
    }

    // 3. GET /postings (search with filters)
    @GetMapping
    @Operation(
        summary = "Search job postings",
        description = "All filters are optional. Combine any subset: ?title=java&location=remote&seniority=JUNIOR&tag=spring-boot&status=OPEN"
    )
    public ResponseEntity<Page<JobPostingResponseDTO>> searchPostings(
            @Parameter(description = "Filter by title (partial match)")    @RequestParam(required = false) String title,
            @Parameter(description = "Filter by location (partial match)") @RequestParam(required = false) String location,
            @Parameter(description = "Filter by seniority level")          @RequestParam(required = false) Seniority seniority,
            @Parameter(description = "Filter by tag (partial match)")      @RequestParam(required = false) String tag,
            @Parameter(description = "Filter by status: OPEN or CLOSED")  @RequestParam(required = false) PostingStatus status,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(
            postingService.searchPostings(title, location, seniority, tag, status, pageable));
    }

    // 4. PATCH /postings/{id}/close
    @PatchMapping("/{id}/close")
    @Operation(
        summary = "Close a job posting",
        description = "No new applications are accepted after closing. Returns 409 if already closed."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Posting closed"),
        @ApiResponse(responseCode = "404", description = "Posting not found"),
        @ApiResponse(responseCode = "409", description = "Posting is already closed"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<JobPostingResponseDTO> closePosting(
            @Parameter(description = "Posting ID") @PathVariable Long id) {
        return ResponseEntity.ok(postingService.closePosting(id));
    }

    // 5. PUT /postings/{id} — update posting details
    @PutMapping("/{id}")
    @Operation(summary = "Update a job posting",
        description = "Cannot update a closed posting.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Posting updated"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "404", description = "Posting not found"),
        @ApiResponse(responseCode = "409", description = "Posting is closed"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<JobPostingResponseDTO> updatePosting(
            @Parameter(description = "Posting ID") @PathVariable Long id,
            @Valid @RequestBody JobPostingRequestDTO dto) {
        return ResponseEntity.ok(postingService.updatePosting(id, dto));
    }

    // 6. DELETE /postings/{id} — soft delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a job posting",
        description = "Sets deletedAt. Posting is excluded from all queries.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Posting deleted"),
        @ApiResponse(responseCode = "404", description = "Posting not found"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<Void> deletePosting(
            @Parameter(description = "Posting ID") @PathVariable Long id) {
        postingService.deletePosting(id);
        return ResponseEntity.noContent().build();
    }

    // 7. POST /postings/{id}/applications
    @PostMapping("/{id}/applications")
    @Operation(
        summary = "Submit an application to a posting",
        description = """
            Enforces the business invariant:
            a candidate may submit at most **one active application** per posting.
            Active = status in (PENDING, SHORTLIST).
            A second application while the first is active returns **409 Conflict**.
            Also returns 409 if the posting is CLOSED.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Application submitted"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "404", description = "Posting or candidate not found"),
        @ApiResponse(responseCode = "409", description = "Duplicate active application or posting closed"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<ApplicationResponseDTO> submitApplication(
            @Parameter(description = "Posting ID") @PathVariable Long id,
            @Valid @RequestBody ApplicationRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(applicationService.submitApplication(id, dto));
    }

    // 8. GET /postings/{id}/applications — all applications for a posting
    @GetMapping("/{id}/applications")
    @Operation(summary = "List applications for a posting",
        description = "Optionally filter by ?status=PENDING|SHORTLIST|HIRED|REJECTED")
    public ResponseEntity<Page<ApplicationResponseDTO>> getApplicationsForPosting(
            @Parameter(description = "Posting ID") @PathVariable Long id,
            @Parameter(description = "Filter by application status") @RequestParam(required = false) com.example.jobboard.enums.ApplicationStatus status,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(
            applicationService.getApplicationsByPosting(id, status, pageable));
    }
}
