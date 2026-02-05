package main.dto.params;

import lombok.Getter;
import lombok.Setter;
import main.validation.ValidStatsPeriod;
import main.validation.ValidTimeZone;

import java.time.Instant;

@Getter
@Setter
@ValidStatsPeriod
public class BaseStatsParams {

    private Instant from;
    private Instant to;

    @ValidTimeZone
    private String timezone = "UTC";
}
