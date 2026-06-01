package com.example.jobboard.controller;

import com.example.jobboard.dto.*;
import com.example.jobboard.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Manage application status transitions and retrieval")
public class ApplicationController {

    private final ApplicationService applicationService;

    // PATCH /applications/{id}/status
    @PatchMapping("/{id}/status")
    @Operation(
        summary = "Move application through the pipeline",
        description = """
            Valid transitions:
            - PENDING → SHORTLIST
            - PENDING → REJECTED
            - SHORTLIST → HIRED
            - SHORTLIST → REJECTED

            HIRED and REJECTED are terminal — no further transitions allowed.
            Invalid transition returns 409 Conflict.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Status updated"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "404", description = "Application not found"),
        @ApiResponse(responseCode = "409", description = "Invalid status transition"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<ApplicationResponseDTO> updateStatus(
            @Parameter(description = "Application ID") @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateDTO dto) {
        return ResponseEntity.ok(applicationService.updateStatus(id, dto));
    }

    // GET /applications/{id}
    @GetMapping("/{id}")
    @Operation(summary = "Get application by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Application found"),
        @ApiResponse(responseCode = "404", description = "Application not found"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<ApplicationResponseDTO> getApplicationById(
            @Parameter(description = "Application ID") @PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplicationById(id));
    }

    // DELETE /applications/{id}
    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete an application",
        description = "Sets deletedAt. Application is excluded from all queries.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Application deleted"),
        @ApiResponse(responseCode = "404", description = "Application not found"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<Void> deleteApplication(
            @Parameter(description = "Application ID") @PathVariable Long id) {
        applicationService.deleteApplication(id);
        return ResponseEntity.noContent().build();
    }
}
