package main.dto.params;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RuleMatchParams extends BaseStatsParams {

    @Min(value = 1, message = "top должен быть не менее 1")
    @Max(value = 100, message = "top не может превышать 100")
    private Integer top = 20;
}
