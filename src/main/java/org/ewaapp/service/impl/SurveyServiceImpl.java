package org.ewaapp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.ewaapp.model.dto.SurveyRequestDTO;
import org.ewaapp.model.dto.SurveyResponseDTO;
import org.ewaapp.model.entity.SurveyResultEntity;
import org.ewaapp.repository.SurveyResultRepository;
import org.ewaapp.service.RecommendationService;
import org.ewaapp.service.SurveyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SurveyServiceImpl implements SurveyService {

    private final SurveyResultRepository surveyResultRepository;
    private final TelegramService telegramService;
    private final RecommendationService recommendationService;

    // Маппинг ответов на баллы
    private static final Map<String, Integer> SCORE_MAPPING = new HashMap<>();

    static {
        SCORE_MAPPING.put("Менее 4 часов", 1);
        SCORE_MAPPING.put("4-8 часов", 3);
        SCORE_MAPPING.put("Более 8 часов", 5);
        SCORE_MAPPING.put("Почти никогда", 1);
        SCORE_MAPPING.put("Иногда", 3);
        SCORE_MAPPING.put("Практически ежедневно", 5);
        SCORE_MAPPING.put("Нет, всегда хороший свет", 1);
        SCORE_MAPPING.put("Часто/регулярно", 5);
        SCORE_MAPPING.put("Да, постоянно", 1);
        SCORE_MAPPING.put("Иногда/только на телефоне", 3);
        SCORE_MAPPING.put("Нет", 5);
        SCORE_MAPPING.put("Не знаю", 3);
        SCORE_MAPPING.put("Да", 5);
        SCORE_MAPPING.put("Каждый день", 1);
        SCORE_MAPPING.put("1-2 раза в неделю", 3);
        SCORE_MAPPING.put("Практически никогда", 5);
    }

    @Override
    public SurveyResponseDTO processSurvey(SurveyRequestDTO request) {
        log.info("Обработка анкеты для @{}", request.getTelegramUsername());

        // 1. Расчет баллов
        int totalScore = calculateTotalScore(request.getAnswers());
        String riskLevel = determineRiskLevel(totalScore);
        String recommendations = recommendationService.generateRecommendations(riskLevel, request.getAnswers());

        // 2. Создание сущности
        SurveyResultEntity result = new SurveyResultEntity();
        result.setTelegramUsername(request.getTelegramUsername());
        result.setVkUserId(request.getVkUserId());
        result.setAnswers(request.getAnswers());
        result.setTotalScore(totalScore);
        result.setRiskLevel(riskLevel);
        result.setRecommendations(recommendations);
        result.setTelegramSent(false);
        result.setSendAttempts(0);
        // chatId пока null, будет заполнен позже

        // 3. Сохранение в БД
        SurveyResultEntity savedResult = surveyResultRepository.save(result);
        log.info("Результат сохранен с ID: {}, баллы: {}, риск: {}",
                savedResult.getId(), totalScore, riskLevel);

        // 4. Отправка в Telegram
        boolean sent = telegramService.sendResults(savedResult);

        // 5. Формирование ответа
        String message;
        if (sent) {
            message = "✅ Анкета обработана! Результаты отправлены в Telegram.";
        } else {
            message = String.format("""
                ⚠️ Анкета сохранена, но не удалось отправить результаты в Telegram.
                
                Чтобы получать результаты в Telegram:
                1. Найдите бота @%s
                2. Напишите ему любое сообщение
                3. После этого результаты придут автоматически
                
                Ваши данные сохранены. Как только вы напишете боту, 
                результаты будут отправлены повторно.
                """, telegramService.getBotUsername());
        }

        return SurveyResponseDTO.builder()
                .id(savedResult.getId())
                .telegramUsername(savedResult.getTelegramUsername())
                .totalScore(savedResult.getTotalScore())
                .riskLevel(savedResult.getRiskLevel())
                .recommendations(savedResult.getRecommendations())
                .createdAt(savedResult.getCreatedAt())
                .telegramSent(sent)
                .message(message)
                .build();
    }

    /**
     * Расчет общего балла
     */
    private int calculateTotalScore(List<String> answers) {
        int total = 0;
        for (String answer : answers) {
            total += SCORE_MAPPING.getOrDefault(answer, 0);
        }
        return total;
    }

    /**
     * Определение уровня риска
     */
    private String determineRiskLevel(int totalScore) {
        if (totalScore <= 10) {
            return "LOW";
        } else if (totalScore <= 20) {
            return "MEDIUM";
        } else {
            return "HIGH";
        }
    }

    @Override
    public SurveyResponseDTO getResultById(Long id) {
        SurveyResultEntity result = surveyResultRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Результат не найден с ID: " + id));

        return SurveyResponseDTO.builder()
                .id(result.getId())
                .telegramUsername(result.getTelegramUsername())
                .totalScore(result.getTotalScore())
                .riskLevel(result.getRiskLevel())
                .recommendations(result.getRecommendations())
                .createdAt(result.getCreatedAt())
                .telegramSent(result.isTelegramSent())
                .message("Результат найден")
                .build();
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", surveyResultRepository.count());
        // можно добавить больше статистики
        return stats;
    }
}