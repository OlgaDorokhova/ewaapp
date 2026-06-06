package org.ewaapp.mapper;

import org.ewaapp.config.MapStructConfig;
import org.ewaapp.model.SurveyResult;
import org.ewaapp.model.dto.SurveyResponseDTO;
import org.ewaapp.model.dto.SurveyResultDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface SurveyResponseDTOMapper {
    SurveyResponseDTO map(SurveyResult surveyResult);

    List<SurveyResponseDTO> map(List<SurveyResult> surveyResults);

    SurveyResult map(SurveyResponseDTO surveyResponseDTO);
}
