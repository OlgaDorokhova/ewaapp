package org.ewaapp.mapper;

import org.ewaapp.config.MapStructConfig;
import org.ewaapp.model.SurveyResult;
import org.ewaapp.model.dto.SurveyRequestDTO;
import org.ewaapp.model.dto.SurveyResponseDTO;
import org.ewaapp.model.dto.SurveyResultDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface SurveyRequestDTOMapper {
    SurveyResult map(SurveyRequestDTO surveyRequestDTO);
    List<SurveyRequestDTO> map(List<SurveyResult> surveyResults);
    SurveyRequestDTO map(SurveyResult surveyResult);
}
