package com.example.jobboard.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CandidateResponseDTO {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String resumeUrl;
    private int totalApplications;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
