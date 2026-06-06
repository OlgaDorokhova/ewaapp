package org.ewaapp.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ewaapp.mapper.SurveyRequestDTOMapper;
import org.ewaapp.mapper.SurveyResponseDTOMapper;
import org.ewaapp.model.SurveyResult;
import org.ewaapp.model.dto.SurveyRequestDTO;
import org.ewaapp.model.dto.SurveyResponseDTO;
import org.ewaapp.service.SurveyService;
import org.ewaapp.service.impl.SurveyServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/survey")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
public class SurveyController {

    private final SurveyService surveyService;
    private final SurveyResponseDTOMapper surveyResponseDTOMapper;
    private final SurveyRequestDTOMapper surveyRequestDTOMapper;


    @PostMapping
    public ResponseEntity<SurveyResponseDTO> submitSurvey(@Valid @RequestBody SurveyRequestDTO request) {
        log.info("Получены данные анкеты для Telegram: @{}", request.getTelegramUsername());
        log.debug("Количество ответов: {}", request.getAnswers() != null ? request.getAnswers().size() : 0);

        try {
            SurveyResponseDTO surveyResult = surveyService.processSurvey(request);

            return ResponseEntity.ok(surveyResult);

        } catch (IllegalArgumentException e) {
            log.error("Ошибка валидации: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Ошибка при обработке анкеты: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<SurveyResponseDTO> getResult(@PathVariable Long id) {
        try {
            SurveyResponseDTO response = surveyService.getResultById(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Результат не найден: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        return ResponseEntity.ok(surveyService.getStatistics());
    }
}