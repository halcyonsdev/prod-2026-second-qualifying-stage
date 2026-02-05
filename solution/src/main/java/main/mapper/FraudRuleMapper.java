package main.mapper;

import main.dto.fraud.FraudRuleRequest;
import main.dto.fraud.FraudRuleResponse;
import main.entity.FraudRule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.util.List;

@Mapper(componentModel = "spring")
public interface FraudRuleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    FraudRule toEntity(FraudRuleRequest request);

    FraudRuleResponse toResponse(FraudRule rule);

    List<FraudRuleResponse> toResponseList(List<FraudRule> rules);

    default String map(Instant instant) {
        return instant == null ? null : instant.toString();
    }
}
