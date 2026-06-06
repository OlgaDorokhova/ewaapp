package org.ewaapp.mapper;

import org.ewaapp.config.MapStructConfig;
import org.ewaapp.model.SurveyResult;
import org.ewaapp.model.entity.SurveyResultEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = MapStructConfig.class)
public interface SurveyEntityMapper {
    SurveyResultEntity map(SurveyResult surveyResult);
    List<SurveyResultEntity> map(List<SurveyResult> surveyResults);
    SurveyResult map(SurveyResultEntity surveyResultEntity);
}
