package org.ewaapp.repository;

import org.ewaapp.model.entity.SurveyResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SurveyResultRepository extends JpaRepository<SurveyResultEntity, Long> {


    List<SurveyResultEntity> findByRiskLevel(String riskLevel);

    List<SurveyResultEntity> findByTelegramUsernameIgnoreCaseAndTelegramSentFalse(String username);

    List<SurveyResultEntity> findByChatIdIsNotNull();


    @Query("SELECT COUNT(s) FROM SurveyResultEntity s WHERE s.riskLevel = :riskLevel")
    Long countByRiskLevel(String riskLevel);

    @Query("SELECT AVG(s.totalScore) FROM SurveyResultEntity s")
    Double getAverageScore();

    @Query("SELECT s.riskLevel, COUNT(s) FROM SurveyResultEntity s GROUP BY s.riskLevel")
    List<Object[]> getRiskLevelDistribution();

    // Поиск неотправленных результатов
    List<SurveyResultEntity> findByTelegramSentFalse();

    // Поиск неотправленных результатов, где есть chat_id
    List<SurveyResultEntity> findByTelegramSentFalseAndChatIdIsNotNull();

    /**
     * Поиск результатов для повторной отправки
     * @param maxAttempts максимальное количество попыток
     * @param beforeDate дата, после которой можно повторять отправку
     */
    @Query("SELECT s FROM SurveyResultEntity s " +
            "WHERE s.telegramSent = false " +
            "AND s.sendAttempts < :maxAttempts " +
            "AND (s.lastSendAttemptAt IS NULL OR s.lastSendAttemptAt < :beforeDate)")
    List<SurveyResultEntity> findRetryableResults(
            @Param("maxAttempts") int maxAttempts,
            @Param("beforeDate") LocalDateTime beforeDate);

    // Поиск по username (обновление chat_id)
    List<SurveyResultEntity> findByTelegramUsernameIgnoreCase(String username);
}