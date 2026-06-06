package org.ewaapp.model.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SurveyRequestDTO {

    private String timestamp;

    @JsonProperty("telegram")
    @NotBlank(message = "Telegram username обязателен")
    private String telegramUsername;

    
    private Long vkUserId;

    @NotEmpty(message = "Список ответов не может быть пустым")
    @Size(min = 6, max = 6, message = "Должно быть ровно 6 ответов")
    private List<@NotBlank(message = "Ответ не может быть пустым") String> answers;
}
