package main.repository.projection;

import java.math.BigDecimal;
import java.time.Instant;

public interface TimeseriesProjection {

    Instant getBucketStart();
    Long getTxCount();
    BigDecimal getGmv();
    Double getApprovalRate();
    Double getDeclineRate();
}
