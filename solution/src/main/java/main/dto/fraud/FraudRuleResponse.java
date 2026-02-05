package main.dto.fraud;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class FraudRuleResponse {

    private UUID id;
    private String name;
    private String description;
    private String dslExpression;
    private Boolean enabled;
    private Integer priority;
    private String createdAt;
    private String updatedAt;
}
