package main.exception;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import main.dto.ApiError;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleBindingErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, List<FieldError>> grouped = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.groupingBy(FieldError::getField));

        List<ApiError.FieldErrorDetail> details = new ArrayList<>();
        for (var entry : grouped.entrySet()) {
            FieldError priorityError = entry.getValue().stream()
                    .filter(e -> "typeMismatch".equals(e.getCode()) || "missing".equals(e.getCode()))
                    .findFirst()
                    .orElse(entry.getValue().get(0));
            details.add(mapFieldError(priorityError));
        }
        return buildValidationErrorResponseFromDetails(details, request);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiError> handleMethodValidation(HandlerMethodValidationException ex, HttpServletRequest request) {
        List<ApiError.FieldErrorDetail> errors = ex.getAllValidationResults().stream()
                .flatMap(res -> res.getResolvableErrors().stream()
                        .map(err -> ApiError.FieldErrorDetail.builder()
                                .field(res.getMethodParameter().getParameterName())
                                .issue(translateIssue(err.getDefaultMessage()))
                                .rejectedValue(res.getArgument())
                                .build()))
                .collect(Collectors.toList());
        return buildValidationErrorResponseFromDetails(errors, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        List<ApiError.FieldErrorDetail> errors = ex.getConstraintViolations().stream()
                .map(v -> {
                    String path = v.getPropertyPath().toString();
                    return ApiError.FieldErrorDetail.builder()
                            .field(path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path)
                            .issue(v.getMessage()).rejectedValue(v.getInvalidValue()).build();
                }).collect(Collectors.toList());
        return buildValidationErrorResponseFromDetails(errors, request);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiError> handleCustomValidation(ValidationException ex, HttpServletRequest request) {
        return buildValidationErrorResponseFromDetails(ex.getErrors(), request);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessException ex, HttpServletRequest request) {
        return buildResponse(ex.getErrorCode(), ex.getMessage(), request, ex.getDetails(), null);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, JsonParseException.class, MismatchedInputException.class})
    public ResponseEntity<ApiError> handleReadable(Exception ex, HttpServletRequest request) {
        Throwable cause = (ex instanceof HttpMessageNotReadableException) ? ex.getCause() : ex;
        if (cause instanceof InvalidFormatException || (cause instanceof MismatchedInputException && cause.getMessage().contains("reference chain"))) {
            JsonMappingException jme = (JsonMappingException) cause;
            String field = extractFieldName(jme);
            String issue = "некорректный формат данных";
            Object rejected = null;
            if (cause instanceof InvalidFormatException ife) {
                issue = "должно быть типа " + getLocalizedTypeName(ife.getTargetType());
                rejected = ife.getValue();
            }
            return buildValidationErrorResponseFromDetails(List.of(new ApiError.FieldErrorDetail(field, issue, rejected)), request);
        }
        return buildResponse(ErrorCode.BAD_REQUEST, "Некорректный синтаксис JSON-запроса", request, null, null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String typeName = getLocalizedTypeName(ex.getRequiredType());
        var detail = ApiError.FieldErrorDetail.builder()
                .field(ex.getName())
                .issue("некорректный формат значения, ожидался " + typeName)
                .rejectedValue(ex.getValue())
                .build();
        return buildValidationErrorResponseFromDetails(List.of(detail), request);
    }

    private ApiError.FieldErrorDetail mapFieldError(FieldError fieldError) {
        String issue = fieldError.getDefaultMessage();
        String code = fieldError.getCode();
        if ("typeMismatch".equals(code) || (code != null && code.startsWith("typeMismatch"))) {
            issue = translateTypeMismatch(fieldError);
        } else if ("missing".equals(code)) {
            issue = "поле обязательно для заполнения";
        }
        if (issue != null && issue.contains("must be one of")) {
            issue = issue.replace("must be one of", "должно быть одним из");
        }
        return ApiError.FieldErrorDetail.builder().field(fieldError.getField()).issue(issue).rejectedValue(fieldError.getRejectedValue()).build();
    }

    private String translateTypeMismatch(FieldError fieldError) {
        String typeName = "корректный формат";
        if (fieldError.getCodes() != null) {
            for (String c : fieldError.getCodes()) {
                if (c.contains("java.time.Instant")) { typeName = "Дата (ISO 8601)"; break; }
                if (c.contains("java.lang.Integer") || c.contains("int")) { typeName = "Целое число (Integer)"; break; }
                if (c.contains("java.util.UUID")) { typeName = "UUID"; break; }
                if (c.contains("java.lang.Boolean") || c.contains("boolean")) { typeName = "Логическое значение"; break; }
                if (c.contains("java.math.BigDecimal")) { typeName = "Число"; break; }
            }
        }
        return "некорректный тип данных, ожидался " + typeName;
    }

    private ResponseEntity<ApiError> buildValidationErrorResponseFromDetails(List<ApiError.FieldErrorDetail> errors, HttpServletRequest request) {
        return buildResponse(ErrorCode.VALIDATION_FAILED, ErrorCode.VALIDATION_FAILED.getDefaultMessage(), request, null, errors);
    }

    private ResponseEntity<ApiError> buildResponse(ErrorCode code, String msg, HttpServletRequest req, Map<String, Object> det, List<ApiError.FieldErrorDetail> fe) {
        return new ResponseEntity<>(ApiError.builder()
                .code(code.getApiCode()).message(msg).traceId(UUID.randomUUID().toString())
                .timestamp(Instant.now().toString()).path(req.getRequestURI())
                .details(det).fieldErrors(fe).build(), code.getStatus());
    }

    private String translateIssue(String msg) {
        if (msg != null && (msg.contains("Failed to convert") || msg.contains("Invalid format"))) return "некорректный тип данных";
        return msg;
    }

    private String getLocalizedTypeName(Class<?> type) {
        if (type == null) return "другой тип";
        String n = type.getSimpleName();
        return switch (n) {
            case "Instant" -> "Дата (ISO 8601)";
            case "Integer", "int" -> "Целое число (Integer)";
            case "Boolean", "boolean" -> "Логическое значение";
            case "UUID" -> "UUID";
            case "Double", "BigDecimal" -> "Число";
            default -> n;
        };
    }

    private String extractFieldName(JsonMappingException jme) {
        return jme.getPath().stream().map(JsonMappingException.Reference::getFieldName).filter(Objects::nonNull).findFirst().orElse("поле");
    }

    private String determineIssue(JsonMappingException jme) {
        if (jme instanceof InvalidFormatException ife) return "должно быть типа " + getLocalizedTypeName(ife.getTargetType());
        return "некорректный формат данных";
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return buildResponse(ErrorCode.UNAUTHORIZED, ErrorCode.UNAUTHORIZED.getDefaultMessage(), request, null, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleForbidden(AccessDeniedException ex, HttpServletRequest request) {
        return buildResponse(ErrorCode.FORBIDDEN, ErrorCode.FORBIDDEN.getDefaultMessage(), request, null, null);
    }

    @ExceptionHandler({HttpRequestMethodNotSupportedException.class, HttpMediaTypeNotSupportedException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ApiError> handleTransportError(Exception ex, HttpServletRequest request) {
        return buildResponse(ErrorCode.BAD_REQUEST, "Ошибка протокола: " + ex.getMessage(), request, null, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAll(Exception ex, HttpServletRequest request) {
        String tid = UUID.randomUUID().toString();
        log.error("Critical error [{}]: ", tid, ex);
        return ResponseEntity.status(500).body(ApiError.builder()
                .code("INTERNAL_SERVER_ERROR").message("Внутренняя ошибка сервера")
                .traceId(tid).timestamp(Instant.now().toString()).path(request.getRequestURI()).build());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoResource(NoResourceFoundException ex, HttpServletRequest request) {
        return buildResponse(
                ErrorCode.NOT_FOUND,
                "Эндпоинт не найден: " + request.getRequestURI(),
                request,
                null,
                null
        );
    }
}