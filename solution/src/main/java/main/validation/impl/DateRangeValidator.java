package main.validation.impl;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import main.dto.params.BaseStatsParams;
import main.dto.params.TransactionFilterParams;
import main.validation.ValidDateRange;

import java.time.Duration;
import java.time.Instant;

public class DateRangeValidator implements ConstraintValidator<ValidDateRange, Object> {

    private static final long MAX_DAYS = 90;

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        Instant from;
        Instant to;

        if (value instanceof TransactionFilterParams p) {
            from = p.getFrom();
            to = p.getTo();
        } else if (value instanceof BaseStatsParams p) {
            from = p.getFrom();
            to = p.getTo();
        } else {
            return true;
        }

        if (from == null && to == null) return true;

        Instant effectiveTo = (to != null) ? to : Instant.now();

        boolean isValid = true;
        context.disableDefaultConstraintViolation();

        if (from != null && !from.isBefore(effectiveTo)) {
            addError(context, "from", "дата 'from' должна быть строго меньше 'to'");
            isValid = false;
        }

        if (from != null) {
            long daysBetween = Duration.between(from, effectiveTo).toDays();
            if (daysBetween > MAX_DAYS) {
                addError(context, "to", "максимальный период поиска составляет 90 дней");
                isValid = false;
            }
        }

        return isValid;
    }

    private void addError(ConstraintValidatorContext context, String field, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
