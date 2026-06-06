package org.ewaapp.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SurveyResult {

    private String telegramUsername;
    private Long chatId;
    private Long vkUserId;
    private Integer totalScore;
    private String riskLevel;
    private String recommendations;
    private List<String> answers;
    private LocalDateTime createdAt;
}
