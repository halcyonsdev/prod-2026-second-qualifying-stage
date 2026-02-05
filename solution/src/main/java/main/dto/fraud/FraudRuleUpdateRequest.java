package main.dto.fraud;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import main.validation.JsonRequired;
import org.openapitools.jackson.nullable.JsonNullable;

@Data
public class FraudRuleUpdateRequest {

    @JsonRequired(allowNull = false)
    @Size(min = 3, max = 120, message = "название должно быть от 3 до 120 символов")
    private JsonNullable<String> name = JsonNullable.undefined();

    @JsonRequired(allowNull = false)
    @Size(min = 3, max = 2000, message = "выражение DSL должно быть от 3 до 2000 символов")
    private JsonNullable<String> dslExpression = JsonNullable.undefined();

    @JsonRequired(allowNull = false)
    private JsonNullable<Boolean> enabled = JsonNullable.undefined();

    @JsonRequired(allowNull = false)
    @Min(value = 1, message = "приоритет должен быть не меньше 1")
    private JsonNullable<Integer> priority = JsonNullable.undefined();

    @Size(max = 500, message = "описание не должно превышать 500 символов")
    private JsonNullable<String> description = JsonNullable.undefined();
}