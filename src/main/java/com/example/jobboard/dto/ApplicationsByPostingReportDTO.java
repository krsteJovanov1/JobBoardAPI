package com.example.jobboard.dto;

import com.example.jobboard.enums.ApplicationStatus;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApplicationsByPostingReportDTO {
    private Long postingId;
    private String postingTitle;
    private String companyName;
    private ApplicationStatus status;
    private Long count;
}
