package org.ewaapp.service;

import org.ewaapp.model.dto.SurveyRequestDTO;

import java.util.List;

public interface ScoreCalculatorService {
    int calculateTotalScore(List<String> answers);
    String determineRiskLevel(int totalScore);
}
