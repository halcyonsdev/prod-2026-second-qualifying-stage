package main.exception;

import lombok.Getter;

@Getter
public class DslException extends RuntimeException {

    private final DslErrorCode dslErrorCode;
    private final Integer position;
    private final String near;

    public DslException(DslErrorCode dslErrorCode, String message, Integer position, String near) {
        super(message);
        this.dslErrorCode = dslErrorCode;
        this.position = position;
        this.near = near;
    }

    public DslException(DslErrorCode dslErrorCode, String message) {
        this(dslErrorCode, message, null, null);
    }
}
