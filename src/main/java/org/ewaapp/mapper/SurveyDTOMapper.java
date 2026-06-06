package org.ewaapp.mapper;

import org.ewaapp.config.MapStructConfig;
import org.ewaapp.model.SurveyResult;
import org.ewaapp.model.dto.SurveyResultDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface SurveyDTOMapper {

    SurveyResultDTO map(SurveyResult surveyResult);

    List<SurveyResultDTO> map(List<SurveyResult> surveyResults);

    SurveyResult map(SurveyResultDTO surveyResultDTO);
}
