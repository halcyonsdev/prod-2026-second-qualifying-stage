package main.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import main.validation.impl.AdminUserIdValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AdminUserIdValidator.class)
public @interface AdminUserIdRequired {

    String message() default "Администратор обязан указать userId";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
