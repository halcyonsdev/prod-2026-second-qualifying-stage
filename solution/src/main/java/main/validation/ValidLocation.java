package main.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import main.validation.impl.LocationValidator;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = LocationValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidLocation {

    String message() default "Координаты (lat/lon) должны передаваться только вместе";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
