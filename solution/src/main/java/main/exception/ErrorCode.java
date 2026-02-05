package main.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    BAD_REQUEST(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Неверный запрос"),
    VALIDATION_FAILED(HttpStatus.UNPROCESSABLE_ENTITY, "VALIDATION_FAILED", "Некоторые поля не прошли валидацию"),

    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Неверный email или пароль"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Токен отсутствует или невалиден"),

    FORBIDDEN(HttpStatus.FORBIDDEN, "FORBIDDEN", "Недостаточно прав для выполнения операции"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "NOT_FOUND", "Ресурс не найден"),

    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS", "Пользователь с таким email уже существует"),
    USER_INACTIVE(HttpStatus.LOCKED, "USER_INACTIVE", "Пользователь деактивирован"),

    RULE_NAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "RULE_NAME_ALREADY_EXISTS", "Правило с таким названием уже существует"),

    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "Произошла внутренняя ошибка сервера");

    private final HttpStatus status;
    private final String apiCode;
    private final String defaultMessage;
}
