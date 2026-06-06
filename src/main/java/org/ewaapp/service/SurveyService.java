package org.ewaapp.service;

import org.ewaapp.model.SurveyResult;
import org.ewaapp.model.dto.SurveyRequestDTO;
import org.ewaapp.model.dto.SurveyResponseDTO;
import org.ewaapp.model.entity.SurveyResultEntity;

import java.util.Map;

public interface SurveyService {
    SurveyResponseDTO processSurvey(SurveyRequestDTO request);
    SurveyResponseDTO getResultById(Long id);
    Map<String, Object> getStatistics();
}
