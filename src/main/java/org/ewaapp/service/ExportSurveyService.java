package org.ewaapp.service;

import org.ewaapp.model.dto.SurveyRequestDTO;
import org.ewaapp.model.SurveyResult;

public interface ExportSurveyService {
    SurveyResult exportSurveyById(Long id);
}
