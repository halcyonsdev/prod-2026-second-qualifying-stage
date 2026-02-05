package main.mapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.processing.Generated;
import main.dto.transaction.TransactionDecisionResponse;
import main.dto.transaction.TransactionRequest;
import main.entity.RuleResult;
import main.entity.Transaction;
import main.entity.TransactionLocation;
import main.entity.support.PaymentChannel;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-25T10:47:25+0300",
    comments = "version: 1.5.5.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.10.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class TransactionMapperImpl implements TransactionMapper {

    @Override
    public Transaction toEntity(TransactionRequest request) {
        if ( request == null ) {
            return null;
        }

        Transaction.TransactionBuilder transaction = Transaction.builder();

        transaction.userId( request.getUserId() );
        transaction.amount( request.getAmount() );
        transaction.currency( request.getCurrency() );
        transaction.timestamp( request.getTimestamp() );
        transaction.merchantId( request.getMerchantId() );
        transaction.merchantCategoryCode( request.getMerchantCategoryCode() );
        transaction.ipAddress( request.getIpAddress() );
        transaction.deviceId( request.getDeviceId() );
        if ( request.getChannel() != null ) {
            transaction.channel( Enum.valueOf( PaymentChannel.class, request.getChannel() ) );
        }
        transaction.location( locationDtoToTransactionLocation( request.getLocation() ) );
        Map<String, Object> map = request.getMetadata();
        if ( map != null ) {
            transaction.metadata( new LinkedHashMap<String, Object>( map ) );
        }

        return transaction.build();
    }

    @Override
    public TransactionDecisionResponse toDecisionResponse(Transaction entity) {
        if ( entity == null ) {
            return null;
        }

        TransactionDecisionResponse.TransactionDecisionResponseBuilder transactionDecisionResponse = TransactionDecisionResponse.builder();

        transactionDecisionResponse.transaction( transactionToTransactionDto( entity ) );
        transactionDecisionResponse.ruleResults( ruleResultListToRuleResultDtoList( entity.getRuleResults() ) );

        return transactionDecisionResponse.build();
    }

    protected TransactionLocation locationDtoToTransactionLocation(TransactionRequest.LocationDto locationDto) {
        if ( locationDto == null ) {
            return null;
        }

        TransactionLocation.TransactionLocationBuilder transactionLocation = TransactionLocation.builder();

        transactionLocation.country( locationDto.getCountry() );
        transactionLocation.city( locationDto.getCity() );
        transactionLocation.latitude( locationDto.getLatitude() );
        transactionLocation.longitude( locationDto.getLongitude() );

        return transactionLocation.build();
    }

    protected TransactionRequest.LocationDto transactionLocationToLocationDto(TransactionLocation transactionLocation) {
        if ( transactionLocation == null ) {
            return null;
        }

        TransactionRequest.LocationDto.LocationDtoBuilder locationDto = TransactionRequest.LocationDto.builder();

        locationDto.country( transactionLocation.getCountry() );
        locationDto.city( transactionLocation.getCity() );
        locationDto.latitude( transactionLocation.getLatitude() );
        locationDto.longitude( transactionLocation.getLongitude() );

        return locationDto.build();
    }

    protected TransactionDecisionResponse.TransactionDto transactionToTransactionDto(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }

        TransactionDecisionResponse.TransactionDto.TransactionDtoBuilder transactionDto = TransactionDecisionResponse.TransactionDto.builder();

        transactionDto.id( transaction.getId() );
        transactionDto.userId( transaction.getUserId() );
        transactionDto.amount( transaction.getAmount() );
        transactionDto.currency( transaction.getCurrency() );
        transactionDto.status( transaction.getStatus() );
        transactionDto.merchantId( transaction.getMerchantId() );
        transactionDto.merchantCategoryCode( transaction.getMerchantCategoryCode() );
        transactionDto.timestamp( transaction.getTimestamp() );
        transactionDto.ipAddress( transaction.getIpAddress() );
        transactionDto.deviceId( transaction.getDeviceId() );
        transactionDto.channel( transaction.getChannel() );
        transactionDto.location( transactionLocationToLocationDto( transaction.getLocation() ) );
        transactionDto.isFraud( transaction.getIsFraud() );
        Map<String, Object> map = transaction.getMetadata();
        if ( map != null ) {
            transactionDto.metadata( new LinkedHashMap<String, Object>( map ) );
        }
        transactionDto.createdAt( transaction.getCreatedAt() );

        return transactionDto.build();
    }

    protected TransactionDecisionResponse.RuleResultDto ruleResultToRuleResultDto(RuleResult ruleResult) {
        if ( ruleResult == null ) {
            return null;
        }

        TransactionDecisionResponse.RuleResultDto.RuleResultDtoBuilder ruleResultDto = TransactionDecisionResponse.RuleResultDto.builder();

        ruleResultDto.ruleId( ruleResult.getRuleId() );
        ruleResultDto.ruleName( ruleResult.getRuleName() );
        ruleResultDto.priority( ruleResult.getPriority() );
        ruleResultDto.enabled( ruleResult.getEnabled() );
        ruleResultDto.matched( ruleResult.getMatched() );
        ruleResultDto.description( ruleResult.getDescription() );

        return ruleResultDto.build();
    }

    protected List<TransactionDecisionResponse.RuleResultDto> ruleResultListToRuleResultDtoList(List<RuleResult> list) {
        if ( list == null ) {
            return null;
        }

        List<TransactionDecisionResponse.RuleResultDto> list1 = new ArrayList<TransactionDecisionResponse.RuleResultDto>( list.size() );
        for ( RuleResult ruleResult : list ) {
            list1.add( ruleResultToRuleResultDto( ruleResult ) );
        }

        return list1;
    }
}
