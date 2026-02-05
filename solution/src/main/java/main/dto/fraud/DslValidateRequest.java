package main.dto.fraud;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DslValidateRequest {

    @NotBlank(message = "выражение DSL обязательно для заполнения.")
    @Size(min = 3, max = 2000, message = "выражение DSL должно быть от 3 до 2000 символов.")
    private String dslExpression;
}
