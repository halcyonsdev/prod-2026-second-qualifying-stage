package main.exception;

import lombok.Getter;
import main.dto.ApiError;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {

    private final List<ApiError.FieldErrorDetail> errors;

    public ValidationException(List<ApiError.FieldErrorDetail> errors) {
        super(ErrorCode.VALIDATION_FAILED.getDefaultMessage());
        this.errors = errors;
    }

    public ValidationException(String field, String issue, Object rejectedValue) {
        super(ErrorCode.VALIDATION_FAILED.getDefaultMessage());
        this.errors = List.of(ApiError.FieldErrorDetail.builder()
                .field(field)
                .issue(issue)
                .rejectedValue(rejectedValue)
                .build());
    }
}
