package main.dto.params;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import main.entity.support.PaymentChannel;

@Getter
@Setter
public class TimeseriesParams extends BaseStatsParams {

    @Pattern(regexp = "^(?i)(hour|day|week)$", message = "недопустимое значение, ожидалось: hour, day, week")
    private String groupBy = "day";

    private PaymentChannel channel;
}
