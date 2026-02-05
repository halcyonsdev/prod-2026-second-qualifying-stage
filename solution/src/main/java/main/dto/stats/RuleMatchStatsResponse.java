package main.dto.stats;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class RuleMatchStatsResponse {

    private List<RuleMatchRow> items;

    @Data
    @Builder
    public static class RuleMatchRow {

        private UUID ruleId;
        private String ruleName;
        private Long matches;
        private Long uniqueUsers;
        private Long uniqueMerchants;
        private Double shareOfDeclines;
    }
}
