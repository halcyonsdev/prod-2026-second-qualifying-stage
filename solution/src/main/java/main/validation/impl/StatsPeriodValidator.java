package main.validation.impl;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import main.dto.params.BaseStatsParams;
import main.dto.params.TimeseriesParams;
import main.validation.ValidStatsPeriod;

import java.time.Duration;
import java.time.Instant;

public class StatsPeriodValidator implements ConstraintValidator<ValidStatsPeriod, BaseStatsParams> {

    @Override
    public boolean isValid(BaseStatsParams params, ConstraintValidatorContext context) {
        Instant from = params.getFrom();
        Instant to = params.getTo();

        if (from == null && to == null) return true;

        Instant effectiveTo = (to != null) ? to : Instant.now();
        Instant effectiveFrom = (from != null) ? from : effectiveTo.minus(Duration.ofDays(30));

        boolean isValid = true;
        context.disableDefaultConstraintViolation();

        if (!effectiveFrom.isBefore(effectiveTo)) {
            addError(context, "from", "дата 'from' должна быть строго меньше 'to'");
            isValid = false;
        }

        long days = Duration.between(effectiveFrom, effectiveTo).toDays();

        if (params instanceof TimeseriesParams ts) {
            if ("hour".equalsIgnoreCase(ts.getGroupBy())) {
                if (days > 7) {
                    addError(context, "from", "максимальный период для группировки по часам — 7 дней");
                    isValid = false;
                }
            } else {
                if (days > 90) {
                    addError(context, "from", "максимальный период статистики — 90 дней");
                    isValid = false;
                }
            }
        } else {
            if (days > 90) {
                addError(context, "to", "максимальный период статистики составляет 90 дней");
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