package org.ewaapp.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyResponseDTO {

    private Long id;
    private String telegramUsername;
    private Integer totalScore;
    private String riskLevel;
    private String recommendations;
    private LocalDateTime createdAt;
    private Boolean telegramSent;
    private String message;
}
