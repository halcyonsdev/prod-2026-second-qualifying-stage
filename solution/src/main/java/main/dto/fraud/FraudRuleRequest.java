package main.dto.fraud;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudRuleRequest {

    @NotBlank(message = "название правила обязательно для заполнения.")
    @Size(min = 3, max = 120, message = "название правила должно быть от 3 до 120 символов.")
    private String name;

    @Size(max = 500, message = "описание не должно превышать 500 символов.")
    private String description;

    @NotBlank(message = "выражение DSL обязательно для заполнения.")
    @Size(min = 3, max = 2000, message = "выражение DSL должно быть от 3 до 2000 символов.")
    private String dslExpression;

    @Builder.Default
    private Boolean enabled = true;

    @Min(value = 1, message = "приоритет должен быть не меньше 1.")
    private Integer priority = 100;
}
