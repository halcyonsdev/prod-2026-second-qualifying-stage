package main.validation.impl;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import main.validation.EnumValidator;
import org.openapitools.jackson.nullable.JsonNullable;

import java.util.List;
import java.util.stream.Stream;

public class EnumValidatorImpl implements ConstraintValidator<EnumValidator, Object> {

    private List<String> acceptedValues;

    @Override
    public void initialize(EnumValidator constraintAnnotation) {
        this.acceptedValues = Stream.of(constraintAnnotation.enumClass().getEnumConstants())
                .map(Enum::name)
                .toList();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        String stringValue;

        if (value instanceof JsonNullable<?> nullable) {
            if (!nullable.isPresent() || nullable.get() == null) return true;
            stringValue = nullable.get().toString();
        } else {
            stringValue = value.toString();
        }

        boolean isValid = acceptedValues.contains(stringValue);

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "must be one of: " + String.join(", ", acceptedValues)
            ).addConstraintViolation();
        }

        return isValid;
    }
}
