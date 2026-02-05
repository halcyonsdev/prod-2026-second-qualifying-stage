package main.dto.auth;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import main.entity.User;
import main.validation.EnumValidator;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "email обязателен для заполнения.")
    @Pattern(
            regexp = "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[A-Za-z]{2,6}$",
            message = "неверный формат email."
    )
    @Size(max = 254, message = "email не должен превышать 254 символа.")
    private String email;

    @NotBlank(message = "пароль обязателен для заполнения.")
    @Size(min = 8, max = 72, message = "пароль должен быть от 8 до 72 символов.")
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
            message = "пароль должен содержать хотя бы одну букву и одну цифру."
    )
    private String password;

    @NotBlank(message = "полное имя обязательно для заполнения.")
    @Size(min = 2, max = 200, message = "полное имя должно быть от 2 до 200 символов.")
    private String fullName;

    @Min(value = 18, message = "возраст должен быть не меньше 18 лет.")
    @Max(value = 120, message = "возраст должен быть не больше 120 лет.")
    private Integer age;

    @Size(max = 32, message = "регион не должен превышать 32 символа.")
    private String region;

    @EnumValidator(enumClass = User.Gender.class)
    private String gender;

    @EnumValidator(enumClass = User.MaritalStatus.class)
    private String maritalStatus;
}
