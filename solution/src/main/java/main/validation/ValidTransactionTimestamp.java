package main.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import main.validation.impl.TransactionTimestampValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TransactionTimestampValidator.class)
public @interface ValidTransactionTimestamp {

    String message() default "Время операции слишком далеко в будущем";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
