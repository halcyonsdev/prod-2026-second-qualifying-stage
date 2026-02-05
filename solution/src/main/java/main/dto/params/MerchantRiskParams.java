package main.dto.params;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MerchantRiskParams extends BaseStatsParams {

    @Pattern(regexp = "^\\d{4}$", message = "MCC должен состоять из 4 цифр")
    private String merchantCategoryCode;

    @Min(value = 1, message = "минимальное значение top — 1")
    @Max(value = 200, message = "максимальное значение top — 200")
    private Integer top = 50;
}
