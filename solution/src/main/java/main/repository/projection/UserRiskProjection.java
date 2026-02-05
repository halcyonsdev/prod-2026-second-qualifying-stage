package main.repository.projection;

import java.math.BigDecimal;
import java.time.Instant;

public interface UserRiskProjection {

    Long getTxCount24h();
    BigDecimal getGmv24h();
    Long getDistinctDevices24h();
    Long getDistinctIps24h();
    Long getDistinctCities24h();
    Double getDeclineRate30d();
    Instant getLastSeenAt();
}
