package org.ewaapp.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SurveyResultDTO {
    private Integer totalScore;
    private String riskLevel;
    private String recommendations;
}
