package com.example.jobboard.dto;

import com.example.jobboard.enums.ApplicationStatus;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApplicationResponseDTO {
    private Long id;
    private Long postingId;
    private String postingTitle;
    private String companyName;
    private Long candidateId;
    private String candidateName;
    private String candidateEmail;
    private ApplicationStatus status;
    private String coverLetter;
    private String statusNote;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
