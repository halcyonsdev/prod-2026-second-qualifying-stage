package main.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "email обязателен для заполнения.")
    @Pattern(
            regexp = "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[A-Za-z]{2,6}$",
            message = "неверный формат email."
    )
    @Size(max = 254, message = "email не должен превышать 254 символа.")
    private String email;

    @NotBlank(message = "пароль обязателен для заполнения.")
    @Size(min = 8, max = 72, message = "пароль должен быть от 8 до 72 символов.")
    private String password;
}
