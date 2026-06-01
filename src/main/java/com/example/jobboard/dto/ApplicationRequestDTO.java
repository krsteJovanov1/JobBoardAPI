package com.example.jobboard.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApplicationRequestDTO {

    @NotNull(message = "Candidate ID is required")
    @Min(value = 1, message = "Candidate ID must be positive")
    private Long candidateId;

    @Size(max = 3000, message = "Cover letter cannot exceed 3000 characters")
    private String coverLetter;
}
