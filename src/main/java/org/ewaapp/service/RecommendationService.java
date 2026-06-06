package org.ewaapp.service;

import org.ewaapp.model.dto.SurveyRequestDTO;

import java.util.List;

public interface RecommendationService {
    String generateRecommendations(String riskLevel, List<String> answers);
}
