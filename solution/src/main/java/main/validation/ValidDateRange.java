package main.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import main.validation.impl.DateRangeValidator;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateRangeValidator.class)
@Documented
public @interface ValidDateRange {
    String message() default "дата 'from' должна быть меньше 'to'";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
