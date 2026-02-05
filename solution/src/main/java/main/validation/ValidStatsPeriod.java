package main.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import main.validation.impl.StatsPeriodValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StatsPeriodValidator.class)
public @interface ValidStatsPeriod {

    String message() default "некорректный период статистики";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
