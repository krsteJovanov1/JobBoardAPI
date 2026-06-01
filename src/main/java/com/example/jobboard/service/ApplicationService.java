package com.example.jobboard.service;

import com.example.jobboard.dto.ApplicationRequestDTO;
import com.example.jobboard.dto.ApplicationResponseDTO;
import com.example.jobboard.dto.ApplicationStatusUpdateDTO;
import com.example.jobboard.dto.ApplicationsByPostingReportDTO;
import com.example.jobboard.entity.Application;
import com.example.jobboard.entity.Candidate;
import com.example.jobboard.entity.JobPosting;
import com.example.jobboard.enums.ApplicationStatus;
import com.example.jobboard.enums.PostingStatus;
import com.example.jobboard.exception.BusinessRuleException;
import com.example.jobboard.exception.ResourceNotFoundException;
import com.example.jobboard.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobPostingService postingService;
    private final CandidateService candidateService;

    /**
     * Submit an application — enforces the core business invariant:
     * a candidate may not submit a second application to the same posting
     * while an earlier one is still ACTIVE (PENDING or SHORTLIST).
     */
    public ApplicationResponseDTO submitApplication(Long postingId, ApplicationRequestDTO dto) {
        JobPosting posting = postingService.findActiveById(postingId);
        Candidate candidate = candidateService.findActiveById(dto.getCandidateId());

        // Rule 1: posting must be OPEN
        if (posting.getStatus() == PostingStatus.CLOSED) {
            throw new BusinessRuleException(
                "Job posting " + postingId + " is closed and no longer accepting applications.");
        }

        // Rule 2: candidate must not have an active application for this posting
        // "active" is defined once in ApplicationStatus.isActive() as PENDING or SHORTLIST
        if (applicationRepository.existsActiveApplication(postingId, dto.getCandidateId())) {
            throw new BusinessRuleException(
                "Candidate " + dto.getCandidateId() +
                " already has an active application (PENDING or SHORTLIST) " +
                "for posting " + postingId + ". Cannot submit a duplicate.");
        }

        Application app = Application.builder()
            .posting(posting)
            .candidate(candidate)
            .status(ApplicationStatus.PENDING)
            .coverLetter(dto.getCoverLetter())
            .build();

        return toDTO(applicationRepository.save(app));
    }

    /**
     * Move an application through the status pipeline.
     * Valid transitions are defined in ApplicationStatus.canTransitionTo().
     */
    public ApplicationResponseDTO updateStatus(Long applicationId, ApplicationStatusUpdateDTO dto) {
        Application app = findActiveById(applicationId);

        if (!app.getStatus().canTransitionTo(dto.getStatus())) {
            throw new BusinessRuleException(
                "Cannot transition from " + app.getStatus() + " to " + dto.getStatus() +
                ". Valid transitions: " +
                (app.getStatus() == ApplicationStatus.PENDING
                    ? "SHORTLIST, REJECTED"
                    : app.getStatus() == ApplicationStatus.SHORTLIST
                        ? "HIRED, REJECTED"
                        : "none — status is terminal"));
        }

        app.setStatus(dto.getStatus());
        app.setStatusNote(dto.getNote());
        return toDTO(applicationRepository.save(app));
    }

    @Transactional(readOnly = true)
    public ApplicationResponseDTO getApplicationById(Long id) {
        return toDTO(findActiveById(id));
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponseDTO> getApplicationsByCandidate(Long candidateId, Pageable pageable) {
        candidateService.findActiveById(candidateId); // validate candidate exists
        return applicationRepository
            .findByCandidateIdAndDeletedAtIsNull(candidateId, pageable)
            .map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponseDTO> getApplicationsByPosting(
            Long postingId, ApplicationStatus status, Pageable pageable) {
        postingService.findActiveById(postingId); // validate posting exists
        if (status != null) {
            return applicationRepository
                .findByPostingIdAndStatusAndDeletedAtIsNull(postingId, status, pageable)
                .map(this::toDTO);
        }
        return applicationRepository
            .findByPostingIdAndDeletedAtIsNull(postingId, pageable)
            .map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public List<ApplicationsByPostingReportDTO> getApplicationsByPostingReport() {
        return applicationRepository.getApplicationsByPostingReport();
    }

    public void deleteApplication(Long id) {
        Application app = findActiveById(id);
        app.setDeletedAt(LocalDateTime.now());
        applicationRepository.save(app);
    }

    @Transactional(readOnly = true)
    public Object getSummary() {
        long total = applicationRepository.countByDeletedAtIsNull();
        return Map.of("totalActiveApplications", total);
    }

    private Application findActiveById(Long id) {
        return applicationRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new ResourceNotFoundException("Application", id));
    }

    private ApplicationResponseDTO toDTO(Application a) {
        return ApplicationResponseDTO.builder()
            .id(a.getId())
            .postingId(a.getPosting().getId())
            .postingTitle(a.getPosting().getTitle())
            .companyName(a.getPosting().getCompanyName())
            .candidateId(a.getCandidate().getId())
            .candidateName(a.getCandidate().getFullName())
            .candidateEmail(a.getCandidate().getEmail())
            .status(a.getStatus())
            .coverLetter(a.getCoverLetter())
            .statusNote(a.getStatusNote())
            .createdAt(a.getCreatedAt())
            .updatedAt(a.getUpdatedAt())
            .build();
    }
}
