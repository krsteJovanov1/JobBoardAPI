package com.example.jobboard.dto;

import com.example.jobboard.enums.ApplicationStatus;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApplicationStatusUpdateDTO {

    @NotNull(message = "Status is required")
    private ApplicationStatus status;

    @Size(max = 500, message = "Note cannot exceed 500 characters")
    private String note;
}
