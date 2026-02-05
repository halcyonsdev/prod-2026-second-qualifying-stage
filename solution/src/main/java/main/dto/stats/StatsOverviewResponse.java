package main.dto.stats;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
public class StatsOverviewResponse {

    private Instant from;
    private Instant to;
    private Long volume;
    private BigDecimal gmv;
    private Double approvalRate;
    private Double declineRate;
    private List<TopMerchantDto> topRiskMerchants;

    @Data
    @Builder
    public static class TopMerchantDto {

        private String merchantId;
        private String merchantCategoryCode;
        private Long txCount;
        private BigDecimal gmv;
        private Double declineRate;
    }
}
