package org.ewaapp.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "survey_results")
public class SurveyResultEntity {

    // ========== ОСНОВНЫЕ ПОЛЯ ==========

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "telegram_username", nullable = false)
    private String telegramUsername;

    @Column(name = "chat_id")
    private Long chatId;

    @Column(name = "vk_user_id")
    private Long vkUserId;

    @Column(name = "total_score", nullable = false)
    private Integer totalScore;

    @Column(name = "risk_level", nullable = false, length = 20)
    private String riskLevel;

    @Column(name = "recommendations", length = 2000)
    private String recommendations;

    // ========== ОТВЕТЫ НА ВОПРОСЫ ==========

    @ElementCollection
    @CollectionTable(name = "survey_answers",
            joinColumns = @JoinColumn(name = "survey_result_id"))
    @Column(name = "answer", length = 500)
    private List<String> answers = new ArrayList<>();

    // ========== ПОЛЯ ДЛЯ ТЕЛЕГРАМ ==========

    @Column(name = "telegram_sent", nullable = false)
    private boolean telegramSent = false;

    @Column(name = "sent_to_telegram_at")
    private LocalDateTime sentToTelegramAt;

    // ========== ПОЛЯ ДЛЯ РЕТРАЕВ ==========

    @Column(name = "send_attempts")
    private Integer sendAttempts = 0;

    @Column(name = "last_send_attempt_at")
    private LocalDateTime lastSendAttemptAt;

    // ========== ВРЕМЕННЫЕ ПОЛЯ ==========

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ========== МЕТОДЫ ==========

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.sendAttempts == null) {
            this.sendAttempts = 0;
        }
    }

    /**
     * Увеличить счетчик попыток отправки
     */
    public void incrementSendAttempts() {
        this.sendAttempts = (this.sendAttempts == null ? 0 : this.sendAttempts) + 1;
        this.lastSendAttemptAt = LocalDateTime.now();
    }

    /**
     * Отметить как успешно отправленное
     */
    public void markAsSent() {
        this.telegramSent = true;
        this.sentToTelegramAt = LocalDateTime.now();
    }

    /**
     * Проверка, можно ли повторно отправить
     */
    public boolean isRetryable(int maxAttempts) {
        return !this.telegramSent &&
                (this.sendAttempts == null || this.sendAttempts < maxAttempts);
    }
}