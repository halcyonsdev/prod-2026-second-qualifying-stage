package main.repository.projection;

import java.math.BigDecimal;

public interface TotalStatsProjection {

    Long getVolume();
    BigDecimal getGmv();
    Long getApprovedCount();
}
