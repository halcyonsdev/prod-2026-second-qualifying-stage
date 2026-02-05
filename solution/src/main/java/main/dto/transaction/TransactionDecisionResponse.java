package main.dto.transaction;

import lombok.Builder;
import lombok.Data;
import main.entity.support.PaymentChannel;
import main.entity.support.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class TransactionDecisionResponse {

    private TransactionDto transaction;
    private List<RuleResultDto> ruleResults;

    @Data
    @Builder
    public static class TransactionDto {

        private UUID id;
        private UUID userId;
        private BigDecimal amount;
        private String currency;
        private TransactionStatus status;
        private String merchantId;
        private String merchantCategoryCode;
        private Instant timestamp;
        private String ipAddress;
        private String deviceId;
        private PaymentChannel channel;
        private TransactionRequest.LocationDto location;
        private Boolean isFraud;
        private Map<String, Object> metadata;
        private Instant createdAt;
    }

    @Data
    @Builder
    public static class RuleResultDto {

        private UUID ruleId;
        private String ruleName;
        private Integer priority;
        private Boolean enabled;
        private Boolean matched;
        private String description;
    }

}
