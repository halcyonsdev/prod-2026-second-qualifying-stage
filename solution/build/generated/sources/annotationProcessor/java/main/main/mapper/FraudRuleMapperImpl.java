package main.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import main.dto.fraud.FraudRuleRequest;
import main.dto.fraud.FraudRuleResponse;
import main.entity.FraudRule;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T19:33:38+0300",
    comments = "version: 1.5.5.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.10.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class FraudRuleMapperImpl implements FraudRuleMapper {

    @Override
    public FraudRule toEntity(FraudRuleRequest request) {
        if ( request == null ) {
            return null;
        }

        FraudRule.FraudRuleBuilder fraudRule = FraudRule.builder();

        fraudRule.name( request.getName() );
        fraudRule.description( request.getDescription() );
        fraudRule.dslExpression( request.getDslExpression() );
        fraudRule.enabled( request.getEnabled() );
        fraudRule.priority( request.getPriority() );

        return fraudRule.build();
    }

    @Override
    public FraudRuleResponse toResponse(FraudRule rule) {
        if ( rule == null ) {
            return null;
        }

        FraudRuleResponse.FraudRuleResponseBuilder fraudRuleResponse = FraudRuleResponse.builder();

        fraudRuleResponse.id( rule.getId() );
        fraudRuleResponse.name( rule.getName() );
        fraudRuleResponse.description( rule.getDescription() );
        fraudRuleResponse.dslExpression( rule.getDslExpression() );
        fraudRuleResponse.enabled( rule.getEnabled() );
        fraudRuleResponse.priority( rule.getPriority() );
        fraudRuleResponse.createdAt( map( rule.getCreatedAt() ) );
        fraudRuleResponse.updatedAt( map( rule.getUpdatedAt() ) );

        return fraudRuleResponse.build();
    }

    @Override
    public List<FraudRuleResponse> toResponseList(List<FraudRule> rules) {
        if ( rules == null ) {
            return null;
        }

        List<FraudRuleResponse> list = new ArrayList<FraudRuleResponse>( rules.size() );
        for ( FraudRule fraudRule : rules ) {
            list.add( toResponse( fraudRule ) );
        }

        return list;
    }
}
