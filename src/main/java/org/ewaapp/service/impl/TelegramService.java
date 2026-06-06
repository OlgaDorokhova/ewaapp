package org.ewaapp.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.ewaapp.model.entity.SurveyResultEntity;
import org.ewaapp.repository.SurveyResultRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class TelegramService {

    private final SurveyResultRepository surveyResultRepository;

    private RestTemplate restTemplate;
    private ObjectMapper objectMapper;
    private final Map<String, Long> userChatIdsCache = new ConcurrentHashMap<>();
    private Long lastUpdateId = 0L;

    @Value("${telegram.bot.token:}")
    private String botToken;

    @Value("${telegram.bot.username:}")
    private String botUsername;

    @Value("${telegram.enabled:false}")
    private boolean enabled;

    @Value("${telegram.retry.max-attempts:5}")
    private int maxRetryAttempts;

    @PostConstruct
    public void init() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();

        if (enabled) {
            log.info("Telegram сервис инициализирован. bot: @{}, maxRetryAttempts: {}",
                    botUsername, maxRetryAttempts);
            loadChatIdsFromDatabase();
            fetchUpdates();
        } else {
            log.warn("Telegram сервис ОТКЛЮЧЕН");
        }
    }

    /**
     * Загрузка существующих chat_id из базы данных в кэш
     */
    private void loadChatIdsFromDatabase() {
        List<SurveyResultEntity> resultsWithChatId = surveyResultRepository.findByChatIdIsNotNull();
        for (SurveyResultEntity result : resultsWithChatId) {
            if (result.getChatId() != null && result.getTelegramUsername() != null) {
                userChatIdsCache.put(result.getTelegramUsername().toLowerCase(), result.getChatId());
            }
        }
        log.info("📦 Загружено {} chat_id из базы данных", userChatIdsCache.size());
    }

    /**
     * Получение обновлений от Telegram (кто написал боту)
     */
    @Scheduled(fixedDelay = 30000)
    public void fetchUpdates() {
        if (!enabled) return;

        try {
            String url = String.format(
                    "https://api.telegram.org/bot%s/getUpdates?offset=%d&timeout=10",
                    botToken, lastUpdateId + 1
            );

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("ok") && root.get("ok").asBoolean() && root.has("result")) {
                JsonNode results = root.get("result");

                for (JsonNode update : results) {
                    long updateId = update.get("update_id").asLong();
                    lastUpdateId = Math.max(lastUpdateId, updateId);

                    JsonNode message = update.get("message");
                    if (message != null) {
                        JsonNode from = message.get("from");
                        JsonNode chat = message.get("chat");

                        if (from != null && chat != null) {
                            Long chatId = chat.get("id").asLong();
                            String username = from.has("username") ?
                                    from.get("username").asText() : null;

                            if (username != null && !username.isEmpty()) {
                                String cleanUsername = username.toLowerCase();

                                // Сохраняем в кэш
                                userChatIdsCache.put(cleanUsername, chatId);
                                log.info("✅ Получен chat_id для @{}: {}", username, chatId);

                                // Обновляем chat_id в базе и отправляем отложенные сообщения
                                processUserChatId(username, chatId);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Ошибка получения обновлений: {}", e.getMessage());
        }
    }

    /**
     * Обработка полученного chat_id: обновление в БД и отправка отложенных сообщений
     */
    @Transactional
    public void processUserChatId(String username, Long chatId) {
        String cleanUsername = username.toLowerCase();

        // Обновляем chat_id во всех результатах этого пользователя
        List<SurveyResultEntity> userResults = surveyResultRepository.findByTelegramUsernameIgnoreCase(cleanUsername);

        for (SurveyResultEntity result : userResults) {
            if (result.getChatId() == null || !result.getChatId().equals(chatId)) {
                result.setChatId(chatId);
                surveyResultRepository.save(result);
                log.debug("Обновлен chat_id для результата ID: {}", result.getId());
            }
        }

        // Отправляем все неотправленные результаты
        sendPendingResults(username, chatId);
    }

    /**
     * Отправка всех неотправленных результатов пользователя
     */
    private void sendPendingResults(String username, Long chatId) {
        List<SurveyResultEntity> pendingResults = surveyResultRepository
                .findByTelegramUsernameIgnoreCaseAndTelegramSentFalse(username.toLowerCase());

        if (pendingResults.isEmpty()) {
            return;
        }

        log.info("🔄 Найдено {} неотправленных результатов для @{}", pendingResults.size(), username);

        for (SurveyResultEntity result : pendingResults) {
            result.setChatId(chatId);
            boolean sent = sendByChatId(chatId, result);

            if (sent) {
                result.setTelegramSent(true);
                result.setSentToTelegramAt(LocalDateTime.now());
                log.info("✅ Отправлен отложенный результат ID: {} для @{}", result.getId(), username);
            } else {
                result.setSendAttempts(result.getSendAttempts() + 1);
                result.setLastSendAttemptAt(LocalDateTime.now());
                log.warn("❌ Не удалось отправить отложенный результат ID: {} для @{}",
                        result.getId(), username);
            }

            surveyResultRepository.save(result);
        }
    }

    /**
     * Основной метод отправки результатов
     */
    @Transactional
    public boolean sendResults(SurveyResultEntity result) {
        if (!enabled) {
            log.warn("Telegram сервис отключен");
            markAsFailed(result, "Сервис отключен");
            return false;
        }

        String username = result.getTelegramUsername();
        if (username == null || username.isEmpty()) {
            log.error("Нет username для результата ID: {}", result.getId());
            markAsFailed(result, "Нет username");
            return false;
        }

        String cleanUsername = username.toLowerCase();
        log.info("Отправка результатов для @{}, попытка {}/{}",
                cleanUsername, result.getSendAttempts() + 1, maxRetryAttempts);

        try {
            // 1. Пробуем отправить по chat_id из результата
            Long chatId = result.getChatId();
            if (chatId != null) {
                boolean sent = sendByChatId(chatId, result);
                if (sent) {
                    markAsSent(result);
                    return true;
                }
            }

            // 2. Пробуем по кэшированному chat_id
            Long cachedChatId = userChatIdsCache.get(cleanUsername);
            if (cachedChatId != null) {
                boolean sent = sendByChatId(cachedChatId, result);
                if (sent) {
                    result.setChatId(cachedChatId);
                    markAsSent(result);
                    return true;
                }
            }

            // 3. Пробуем отправить по username (если пользователь уже писал боту)
            boolean sentByUsername = sendByUsername(cleanUsername, result);
            if (sentByUsername) {
                markAsSent(result);
                return true;
            }

            // 4. Не удалось отправить — сохраняем для повторной попытки
            markAsFailed(result, "Нет chat_id, пользователь не писал боту");
            return false;

        } catch (Exception e) {
            log.error("Ошибка отправки для @{}: {}", cleanUsername, e.getMessage(), e);
            markAsFailed(result, e.getMessage());
            return false;
        }
    }

    /**
     * Отправка по chat_id (надежный способ)
     */
    private boolean sendByChatId(Long chatId, SurveyResultEntity result) {
        String url = String.format("https://api.telegram.org/bot%s/sendMessage", botToken);

        Map<String, Object> body = new HashMap<>();
        body.put("chat_id", chatId);
        body.put("text", formatMessage(result));
        body.put("parse_mode", "HTML");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("✅ Сообщение отправлено по chat_id: {} для @{}", chatId, result.getTelegramUsername());
                return true;
            }
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.BAD_REQUEST &&
                    e.getResponseBodyAsString().contains("chat not found")) {
                log.warn("❌ Chat_id {} не найден для @{}", chatId, result.getTelegramUsername());
            } else {
                log.error("Ошибка Telegram API: {}", e.getResponseBodyAsString());
            }
        } catch (Exception e) {
            log.error("Ошибка отправки по chat_id: {}", e.getMessage());
        }

        return false;
    }

    /**
     * Отправка по username (запасной вариант)
     */
    private boolean sendByUsername(String username, SurveyResultEntity result) {
        String url = String.format("https://api.telegram.org/bot%s/sendMessage", botToken);

        Map<String, Object> body = new HashMap<>();
        body.put("chat_id", "@" + username);
        body.put("text", formatMessage(result));
        body.put("parse_mode", "HTML");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("✅ Сообщение отправлено по username: @{}", username);
                return true;
            }
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.BAD_REQUEST &&
                    e.getResponseBodyAsString().contains("chat not found")) {
                log.warn("❌ Пользователь @{} не начал диалог с ботом. " +
                        "Напишите @{} любое сообщение.", username, botUsername);
            }
        } catch (Exception e) {
            log.error("Ошибка отправки по username: {}", e.getMessage());
        }

        return false;
    }

    /**
     * Отметить результат как успешно отправленный
     */
    private void markAsSent(SurveyResultEntity result) {
        result.setTelegramSent(true);
        result.setSentToTelegramAt(LocalDateTime.now());
        surveyResultRepository.save(result);
    }

    /**
     * Отметить результат как неудачный и увеличить счетчик попыток
     */
    private void markAsFailed(SurveyResultEntity result, String reason) {
        result.setTelegramSent(false);
        result.setSendAttempts(result.getSendAttempts() + 1);
        result.setLastSendAttemptAt(LocalDateTime.now());
        surveyResultRepository.save(result);

        if (result.getSendAttempts() >= maxRetryAttempts) {
            log.warn("⚠️ Превышено максимальное количество попыток ({}) для ID: {}",
                    maxRetryAttempts, result.getId());
        } else {
            log.debug("Сохранено для повторной отправки: ID: {}, причина: {}",
                    result.getId(), reason);
        }
    }

    /**
     * Форматирование сообщения для Telegram
     */
    private String formatMessage(SurveyResultEntity result) {
        return String.format("""
            🧑‍⚕️ <b>Результаты теста зрения</b>
            
            📊 <b>Общий балл:</b> %d/30
            ⚠️ <b>Уровень риска:</b> %s
            
            💡 <b>Рекомендации:</b>
            %s
            
            📅 <b>Дата:</b> %s
            
            -------------------
            <i>Тест проведен через бот @%s</i>
            """,
                result.getTotalScore(),
                getRiskLevelEmoji(result.getRiskLevel()) + " " + result.getRiskLevel(),
                result.getRecommendations() != null ? result.getRecommendations() : "Нет рекомендаций",
                result.getCreatedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
                botUsername
        );
    }

    /**
     * Эмодзи для уровня риска
     */
    private String getRiskLevelEmoji(String riskLevel) {
        return switch (riskLevel.toUpperCase()) {
            case "LOW" -> "🟢";
            case "MEDIUM" -> "🟡";
            case "HIGH" -> "🔴";
            default -> "⚪";
        };
    }

    /**
     * Нормализация username (удаление @ и пробелов)
     */
    private String normalizeUsername(String username) {
        if (username == null || username.trim().isEmpty()) {  
            return "";
        }
        return username.trim().replace("@", "").toLowerCase();
    }

    /**
     * Получение chat_id из кэша по username
     */
    public Long getChatIdByUsername(String username) {
        if (username == null) return null;
        return userChatIdsCache.get(normalizeUsername(username));
    }

    /**
     * Проверка статуса бота
     */
    public boolean checkBotStatus() {
        if (!enabled || botToken == null || botToken.isEmpty()) {
            return false;
        }

        String url = String.format("https://api.telegram.org/bot%s/getMe", botToken);

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            log.error("Ошибка проверки статуса бота: {}", e.getMessage());
            return false;
        }
    }

    public String getBotUsername() {
        return botUsername;
    }

    public boolean isEnabled() {
        return enabled;
    }
}