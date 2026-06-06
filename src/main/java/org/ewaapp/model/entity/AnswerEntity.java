package org.ewaapp.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import org.ewaapp.model.SurveyResult;
//
//@Entity
//@Table(name = "answer")
//public class AnswerEntity {
//    @Id
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "answer_id_seq")
//    @SequenceGenerator(name = "answer_id_seq",
//            sequenceName = "answer_id_seq",
//            allocationSize = 1)  // важно!
//    private Long id;
//
//    private String questionKey;
//    private String questionText;
//    private String selectedOption;
//    private Integer score;
//
//    @ManyToOne
//    @JoinColumn(name = "survey_result_id")
//    private SurveyResultEntity surveyResult;
//}
