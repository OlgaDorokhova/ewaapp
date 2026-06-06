package org.ewaapp.exception.handler;

import org.ewaapp.exception.TelegramException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Component
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(TelegramException.class)
    public ResponseEntity<String> handleTelegramError(TelegramException e) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("TELEGRAM_ERROR, Не удалось отправить сообщение в Telegram, но данные сохранены");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDatabaseError() {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body( "DB_ERROR, Ошибка сохранения данных");
    }
}
