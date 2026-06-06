package org.ewaapp.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.ewaapp.model.entity.SurveyResultEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class VKService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${vk.access-token:}")
    private String accessToken;

    @Value("${vk.api-version:5.131}")
    private String apiVersion;

    @Value("${vk.enabled:false}")
    private boolean enabled;

    @Value("${vk.group-id:}")
    private String groupId;

    public VKService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Отправка сообщения пользователю ВК
     * @param userId ID пользователя ВК
     * @param message текст сообщения
     */
    public boolean sendMessage(Long userId, String message) {
        if (!enabled) {
            log.warn("VK сервис отключен");
            return false;
        }

        try {
            String url = String.format(
                    "https://api.vk.com/method/messages.send?access_token=%s&v=%s",
                    accessToken, apiVersion
            );

            Map<String, Object> body = new HashMap<>();
            body.put("user_id", userId);
            body.put("message", message);
            body.put("random_id", System.currentTimeMillis());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            StringBuilder formData = new StringBuilder();
            for (Map.Entry<String, Object> entry : body.entrySet()) {
                if (formData.length() > 0) formData.append("&");
                formData.append(entry.getKey()).append("=").append(entry.getValue());
            }

            HttpEntity<String> request = new HttpEntity<>(formData.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());

            if (root.has("error")) {
                log.error("Ошибка VK API: {}", root.get("error"));
                return false;
            }

            log.info("✅ Сообщение отправлено пользователю VK ID: {}", userId);
            return true;

        } catch (Exception e) {
            log.error("Ошибка отправки в VK: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Отправка результатов теста
     */
    public boolean sendResults(Long userId, SurveyResultEntity result) {
        String message = formatMessage(result);
        return sendMessage(userId, message);
    }

    /**
     * Получение информации о пользователе по username
     */
    public Long getUserIdByUsername(String username) {
        if (!enabled) return null;

        try {
            String url = String.format(
                    "https://api.vk.com/method/users.get?user_ids=%s&access_token=%s&v=%s",
                    username, accessToken, apiVersion
            );

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());

            if (root.has("response") && root.get("response").isArray() && root.get("response").size() > 0) {
                return root.get("response").get(0).get("id").asLong();
            }

        } catch (Exception e) {
            log.error("Ошибка получения ID пользователя: {}", e.getMessage());
        }

        return null;
    }

    private String formatMessage(SurveyResultEntity result) {
        return String.format("""
            🧑‍⚕️ Результаты теста зрения
            
            📊 Общий балл: %d/30
            ⚠️ Уровень риска: %s
            
            💡 Рекомендации:
            %s
            
            📅 Дата: %s
            
            -------------------
            Тест проведен через бот VK
            """,
                result.getTotalScore(),
                getRiskLevelEmoji(result.getRiskLevel()) + " " + result.getRiskLevel(),
                result.getRecommendations() != null ? result.getRecommendations() : "Нет рекомендаций",
                result.getCreatedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
        );
    }

    private String getRiskLevelEmoji(String riskLevel) {
        return switch (riskLevel.toUpperCase()) {
            case "LOW" -> "🟢";
            case "MEDIUM" -> "🟡";
            case "HIGH" -> "🔴";
            default -> "⚪";
        };
    }

    public boolean isEnabled() {
        return enabled;
    }
}
