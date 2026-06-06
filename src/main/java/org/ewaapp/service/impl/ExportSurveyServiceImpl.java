package org.ewaapp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ewaapp.mapper.SurveyEntityMapper;
import org.ewaapp.model.SurveyResult;
import org.ewaapp.model.dto.SurveyRequestDTO;
import org.ewaapp.model.entity.SurveyResultEntity;
import org.ewaapp.repository.SurveyResultRepository;
import org.ewaapp.service.ExportSurveyService;
import org.ewaapp.service.SurveyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExportSurveyServiceImpl implements ExportSurveyService {
    private final SurveyResultRepository surveyResultRepository;
    private final SurveyEntityMapper surveyEntityMapper;

    @Override
    public SurveyResult exportSurveyById(Long id) {
        SurveyResultEntity surveyResultEntity = surveyResultRepository.findById(id).orElse(null);
        return surveyEntityMapper.map(surveyResultEntity);
    }
}
