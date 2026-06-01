package com.example.jobboard.service;

import com.example.jobboard.dto.JobPostingRequestDTO;
import com.example.jobboard.dto.JobPostingResponseDTO;
import com.example.jobboard.entity.JobPosting;
import com.example.jobboard.enums.PostingStatus;
import com.example.jobboard.enums.Seniority;
import com.example.jobboard.exception.BusinessRuleException;
import com.example.jobboard.exception.ResourceNotFoundException;
import com.example.jobboard.repository.JobPostingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class JobPostingService {

    private final JobPostingRepository postingRepository;

    @Transactional(readOnly = true)
    public Page<JobPostingResponseDTO> searchPostings(
            String title, String location, Seniority seniority,
            String tag, PostingStatus status, Pageable pageable) {
        return postingRepository.search(title, location, seniority, tag, status, pageable)
            .map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public JobPostingResponseDTO getPostingById(Long id) {
        return toDTO(findActiveById(id));
    }

    public JobPostingResponseDTO createPosting(JobPostingRequestDTO dto) {
        JobPosting p = JobPosting.builder()
            .title(dto.getTitle())
            .companyId(dto.getCompanyId())
            .companyName(dto.getCompanyName())
            .location(dto.getLocation())
            .seniority(dto.getSeniority())
            .description(dto.getDescription())
            .tags(dto.getTags() != null ? String.join(",", dto.getTags()) : null)
            .status(PostingStatus.OPEN)
            .build();
        return toDTO(postingRepository.save(p));
    }

    public JobPostingResponseDTO updatePosting(Long id, JobPostingRequestDTO dto) {
        JobPosting p = findActiveById(id);
        if (p.getStatus() == PostingStatus.CLOSED) {
            throw new BusinessRuleException(
                "Cannot update a closed posting. Re-open it first.");
        }
        p.setTitle(dto.getTitle());
        p.setCompanyId(dto.getCompanyId());
        p.setCompanyName(dto.getCompanyName());
        p.setLocation(dto.getLocation());
        p.setSeniority(dto.getSeniority());
        p.setDescription(dto.getDescription());
        p.setTags(dto.getTags() != null ? String.join(",", dto.getTags()) : null);
        return toDTO(postingRepository.save(p));
    }

    public JobPostingResponseDTO closePosting(Long id) {
        JobPosting p = findActiveById(id);
        if (p.getStatus() == PostingStatus.CLOSED) {
            throw new BusinessRuleException("Posting is already closed.");
        }
        p.setStatus(PostingStatus.CLOSED);
        p.setClosedAt(LocalDateTime.now());
        return toDTO(postingRepository.save(p));
    }

    public void deletePosting(Long id) {
        JobPosting p = findActiveById(id);
        p.setDeletedAt(LocalDateTime.now());
        postingRepository.save(p);
    }

    public JobPosting findActiveById(Long id) {
        return postingRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new ResourceNotFoundException("Job posting", id));
    }

    private JobPostingResponseDTO toDTO(JobPosting p) {
        List<String> tagList = (p.getTags() != null && !p.getTags().isBlank())
            ? Arrays.asList(p.getTags().split(","))
            : Collections.emptyList();

        return JobPostingResponseDTO.builder()
            .id(p.getId())
            .title(p.getTitle())
            .companyId(p.getCompanyId())
            .companyName(p.getCompanyName())
            .location(p.getLocation())
            .seniority(p.getSeniority())
            .description(p.getDescription())
            .tags(tagList)
            .status(p.getStatus())
            .applicationCount(p.getApplications() != null ? p.getApplications().size() : 0)
            .closedAt(p.getClosedAt())
            .createdAt(p.getCreatedAt())
            .updatedAt(p.getUpdatedAt())
            .build();
    }
}
