package main.dsl;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DslContext {

    private BigDecimal amount;
    private String currency;
    private String merchantId;
    private String ipAddress;
    private String deviceId;
    private Integer userAge;
    private String userRegion;
}
