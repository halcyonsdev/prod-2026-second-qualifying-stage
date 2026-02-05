package main.dto.stats;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class UserRiskProfileResponse {

    private UUID userId;
    private Long txCount_24h;
    private BigDecimal gmv_24h;
    private Long distinctDevices_24h;
    private Long distinctIps_24h;
    private Long distinctCities_24h;
    private Double declineRate_30d;
    private Instant lastSeenAt;
}
