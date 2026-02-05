package main.validation.impl;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import main.validation.ValidTransactionTimestamp;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class TransactionTimestampValidator implements ConstraintValidator<ValidTransactionTimestamp, Instant> {

    @Override
    public boolean isValid(Instant value, ConstraintValidatorContext context) {
        if (value == null) return true;
        return value.isBefore(Instant.now().plus(5, ChronoUnit.MINUTES));
    }
}
