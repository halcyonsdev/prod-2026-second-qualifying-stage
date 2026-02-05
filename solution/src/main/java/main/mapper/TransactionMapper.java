package main.mapper;

import main.dto.transaction.TransactionDecisionResponse;
import main.dto.transaction.TransactionRequest;
import main.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "isFraud", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "ruleResults", ignore = true)
    Transaction toEntity(TransactionRequest request);

    @Mapping(target = "transaction", source = "entity")
    @Mapping(target = "ruleResults", source = "entity.ruleResults")
    TransactionDecisionResponse toDecisionResponse(Transaction entity);

}
