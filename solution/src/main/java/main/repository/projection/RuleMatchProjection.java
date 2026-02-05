package main.repository.projection;

import java.util.UUID;

public interface RuleMatchProjection {

    UUID getRuleId();
    String getRuleName();
    Long getMatches();
    Long getUniqueUsers();
    Long getUniqueMerchants();
    Double getShareOfDeclines();
}
