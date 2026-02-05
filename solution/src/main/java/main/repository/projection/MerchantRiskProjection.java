package main.repository.projection;

import java.math.BigDecimal;

public interface MerchantRiskProjection {

    String getMerchantId();
    String getMcc();
    Long getTxCount();
    BigDecimal getGmv();
    Double getDeclineRate();
}
