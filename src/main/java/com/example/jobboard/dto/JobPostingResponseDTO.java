package com.example.jobboard.dto;

import com.example.jobboard.enums.PostingStatus;
import com.example.jobboard.enums.Seniority;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JobPostingResponseDTO {
    private Long id;
    private String title;
    private Long companyId;
    private String companyName;
    private String location;
    private Seniority seniority;
    private String description;
    private List<String> tags;
    private PostingStatus status;
    private int applicationCount;
    private LocalDateTime closedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
