package com.example.jobboard.service;

import com.example.jobboard.dto.CandidateRequestDTO;
import com.example.jobboard.dto.CandidateResponseDTO;
import com.example.jobboard.entity.Candidate;
import com.example.jobboard.exception.BusinessRuleException;
import com.example.jobboard.exception.ResourceNotFoundException;
import com.example.jobboard.repository.CandidateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CandidateService {

    private final CandidateRepository candidateRepository;

    @Transactional(readOnly = true)
    public Page<CandidateResponseDTO> getAllCandidates(Pageable pageable) {
        return candidateRepository.findAllByDeletedAtIsNull(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public CandidateResponseDTO getCandidateById(Long id) {
        return toDTO(findActiveById(id));
    }

    @Transactional(readOnly = true)
    public Page<CandidateResponseDTO> searchCandidates(String query, Pageable pageable) {
        return candidateRepository.searchActive(query, pageable).map(this::toDTO);
    }

    public CandidateResponseDTO createCandidate(CandidateRequestDTO dto) {
        if (candidateRepository.existsByEmailAndDeletedAtIsNull(dto.getEmail())) {
            throw new BusinessRuleException(
                "A candidate with email '" + dto.getEmail() + "' already exists");
        }
        Candidate c = Candidate.builder()
            .fullName(dto.getFullName())
            .email(dto.getEmail())
            .phone(dto.getPhone())
            .resumeUrl(dto.getResumeUrl())
            .build();
        return toDTO(candidateRepository.save(c));
    }

    public CandidateResponseDTO updateCandidate(Long id, CandidateRequestDTO dto) {
        Candidate c = findActiveById(id);
        if (!c.getEmail().equals(dto.getEmail()) &&
            candidateRepository.existsByEmailAndDeletedAtIsNull(dto.getEmail())) {
            throw new BusinessRuleException(
                "Email '" + dto.getEmail() + "' is already in use");
        }
        c.setFullName(dto.getFullName());
        c.setEmail(dto.getEmail());
        c.setPhone(dto.getPhone());
        c.setResumeUrl(dto.getResumeUrl());
        return toDTO(candidateRepository.save(c));
    }

    public void deleteCandidate(Long id) {
        Candidate c = findActiveById(id);
        c.setDeletedAt(LocalDateTime.now());
        candidateRepository.save(c);
    }

    public Candidate findActiveById(Long id) {
        return candidateRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new ResourceNotFoundException("Candidate", id));
    }

    private CandidateResponseDTO toDTO(Candidate c) {
        return CandidateResponseDTO.builder()
            .id(c.getId())
            .fullName(c.getFullName())
            .email(c.getEmail())
            .phone(c.getPhone())
            .resumeUrl(c.getResumeUrl())
            .totalApplications(c.getApplications() != null ? c.getApplications().size() : 0)
            .createdAt(c.getCreatedAt())
            .updatedAt(c.getUpdatedAt())
            .build();
    }
}
