package main.service;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.dsl.DslContext;
import main.dsl.DslValidatorService;
import main.dto.ApiError;
import main.dto.params.TransactionFilterParams;
import main.dto.transaction.*;
import main.entity.*;
import main.entity.support.TransactionStatus;
import main.exception.BusinessException;
import main.exception.ErrorCode;
import main.exception.ValidationException;
import main.mapper.TransactionMapper;
import main.repository.FraudRuleRepository;
import main.repository.TransactionRepository;
import main.repository.spec.TransactionSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final FraudRuleRepository ruleRepository;
    private final UserService userService;
    private final DslValidatorService dslValidatorService;
    private final TransactionMapper transactionMapper;
    private final Validator validator;
    private final ObjectMapper objectMapper;

    private static final String ADMIN_TAG = "ROLE_ADMIN";

    public TransactionDecisionResponse processTransaction(
            TransactionRequest request,
            String currentUserId,
            String currentUserRole
    ) {
        User user = resolveAndValidateUser(request, currentUserId, currentUserRole);

        List<FraudRule> activeRules = ruleRepository.findAllByEnabledTrueOrderByPriorityAscIdAsc();
        DslContext dslContext = buildDslContext(request, user);
        List<RuleResult> ruleResults = evaluateAllRules(activeRules, dslContext);

        boolean isFraud = ruleResults.stream().anyMatch(RuleResult::getMatched);
        Transaction savedTransaction = persistTransaction(request, user.getId(), isFraud, ruleResults);

        log.info("Transaction processed: ID={}, isFraud={}, rulesApplied={}",
                savedTransaction.getId(), isFraud, ruleResults.size());

        return transactionMapper.toDecisionResponse(savedTransaction);
    }

    private User resolveAndValidateUser(TransactionRequest request, String currentId, String role) {
        UUID targetId = request.getUserId();
        UUID currentUuid = UUID.fromString(currentId);

        if (!ADMIN_TAG.equals(role) && !request.getUserId().equals(currentUuid)) {
            log.warn("USER {} пытается создать транзакцию для другого пользователя {}", currentId, request.getUserId());
            throw new BusinessException(ErrorCode.FORBIDDEN, "Пользователь может создавать транзакции только для себя");
        }

        User user = userService.findEntityById(targetId);

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "Аккаунт пользователя деактивирован");
        }

        return user;
    }

    private DslContext buildDslContext(TransactionRequest request, User user) {
        return DslContext.builder()
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .merchantId(request.getMerchantId())
                .ipAddress(request.getIpAddress())
                .deviceId(request.getDeviceId())
                .userAge(user.getAge())
                .userRegion(user.getRegion())
                .build();
    }

    private List<RuleResult> evaluateAllRules(List<FraudRule> rules, DslContext dslContext) {
        return rules.stream()
                .map(rule -> evaluateSingleRule(rule, dslContext))
                .collect(Collectors.toList());
    }

    private RuleResult evaluateSingleRule(FraudRule rule, DslContext dslContext) {
        boolean matched;
        String description;

        try {
            matched = dslValidatorService.evaluate(rule.getDslExpression(), dslContext);

            description = String.format("%s, правило %s",
                    rule.getDslExpression(),
                    matched ? "сработало" : "не сработало");
        } catch (Exception e) {
            log.error("Ошибка вычисления правила {}: {}", rule.getId(), e.getMessage());

            matched = false;
            description = String.format("%s, ошибка вычисления: %s",
                    rule.getDslExpression(),
                    e.getMessage());
        }

        return RuleResult.builder()
                .ruleId(rule.getId())
                .ruleName(rule.getName())
                .priority(rule.getPriority())
                .enabled(rule.getEnabled())
                .matched(matched)
                .description(description)
                .build();
    }

    private Transaction persistTransaction(TransactionRequest request, UUID userId, boolean isFraud, List<RuleResult> ruleResults) {
        Transaction transaction = transactionMapper.toEntity(request);
        transaction.setUserId(userId);
        transaction.setIsFraud(isFraud);
        transaction.setStatus(isFraud ? TransactionStatus.DECLINED : TransactionStatus.APPROVED);

        ruleResults.forEach(result -> result.setTransaction(transaction));
        transaction.setRuleResults(ruleResults);

        return transactionRepository.save(transaction);
    }

    public TransactionListResponse getAll(TransactionFilterParams params, String currentUserId, String currentUserRole) {
        UUID targetUserId = ADMIN_TAG.equals(currentUserRole)
                ? params.getUserId()
                : UUID.fromString(currentUserId);

        var pageable = PageRequest.of(params.getPage(), params.getSize(),
                Sort.by(
                        Sort.Order.desc("timestamp"),
                        Sort.Order.desc("id")
                ));

        Specification<Transaction> spec = TransactionSpecification.filter(targetUserId, params.getStatus(), params.getIsFraud(), params.getFrom(), params.getTo());
        Page<Transaction> transactionsPage = transactionRepository.findAll(spec, pageable);

        List<TransactionDecisionResponse.TransactionDto> items = transactionsPage.getContent().stream()
                .map(transaction -> transactionMapper.toDecisionResponse(transaction).getTransaction())
                .toList();

        return TransactionListResponse.builder()
                .items(items)
                .total(transactionsPage.getTotalElements())
                .page(params.getPage())
                .size(params.getSize())
                .build();
    }

    public TransactionDecisionResponse getById(
            UUID id,
            String currentUserId,
            String currentUserRole
    ) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Транзакция не найдена: {}", id);

                    return new BusinessException(ErrorCode.NOT_FOUND, "Транзакция не найдена");
                });

        validateOwnership(transaction, currentUserId, currentUserRole);

        return transactionMapper.toDecisionResponse(transaction);
    }

    private void validateOwnership(Transaction transaction, String currentUserId, String role) {
        boolean isAdmin = ADMIN_TAG.equals(role);
        boolean isOwner = transaction.getUserId().equals(UUID.fromString(currentUserId));

        if (!isAdmin && !isOwner) {
            log.warn("Попытка несанкционированного доступа к транзакции: User={}, Transaction ID={}", currentUserId, transaction.getId());

            throw new BusinessException(ErrorCode.FORBIDDEN, "У вас нет прав для просмотра этой транзакции");
        }
    }

    public BatchTransactionResponse processBatch(
            BatchTransactionRequest request,
            String currentUserId,
            String currentUserRole
    ) {
        List<BatchTransactionResponse.BatchItemResult> results = new ArrayList<>();

        for (int i = 0; i < request.getItems().size(); i++) {
            Object itemRaw = request.getItems().get(i);
            results.add(processSingleBatchItem(itemRaw, i, currentUserId, currentUserRole));
        }

        return new BatchTransactionResponse(results);
    }

    private BatchTransactionResponse.BatchItemResult processSingleBatchItem(
            Object itemRaw,
            int index,
            String currentUserId,
            String currentUserRole
    ) {
        try {
            TransactionRequest request = objectMapper.convertValue(itemRaw, TransactionRequest.class);
            validateRequestData(request);

            TransactionDecisionResponse decision = processTransaction(
                    request, currentUserId, currentUserRole
            );

            return BatchTransactionResponse.BatchItemResult.builder()
                    .index(index)
                    .decision(decision)
                    .build();

        } catch (Exception e) {
            log.warn("Batch item {} failed: {}", index, e.getMessage());

            return BatchTransactionResponse.BatchItemResult.builder()
                    .index(index)
                    .error(buildBatchError(e))
                    .build();
        }
    }

    private BatchTransactionResponse.BatchItemResult.BatchError buildBatchError(Exception e) {
        String code = ErrorCode.INTERNAL_SERVER_ERROR.getApiCode();
        String message;

        if (e instanceof ValidationException ve) {
            code = ErrorCode.VALIDATION_FAILED.getApiCode();
            message = ve.getErrors().stream()
                    .map(err -> err.getField() + ": " + err.getIssue())
                    .collect(Collectors.joining("; "));
        }

        else if (e instanceof IllegalArgumentException && e.getCause() instanceof JsonMappingException jme) {
            code = ErrorCode.VALIDATION_FAILED.getApiCode();
            message = translateJacksonErrorMessage(jme);
        }
        else if (e instanceof BusinessException be) {
            code = be.getErrorCode().getApiCode();
            message = be.getMessage();
        }
        else if (e instanceof JsonMappingException jme) {
            code = ErrorCode.VALIDATION_FAILED.getApiCode();
            message = translateJacksonErrorMessage(jme);
        }
        else {
            log.error("Unexpected batch error: ", e);
            message = "Внутренняя ошибка сервера";
        }

        return BatchTransactionResponse.BatchItemResult.BatchError.builder()
                .code(code)
                .message(message)
                .build();
    }

    private String translateJacksonErrorMessage(JsonMappingException jme) {
        String fieldName = jme.getPath().stream()
                .map(JsonMappingException.Reference::getFieldName)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse("поле");

        if (jme instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException ife) {
            String typeName = getLocalizedTypeName(ife.getTargetType());
            return fieldName + ": некорректный формат данных, ожидался " + typeName;
        }

        return fieldName + ": неверный формат JSON";
    }

    private String getLocalizedTypeName(Class<?> type) {
        if (type == null) return "другой тип";
        String n = type.getSimpleName();
        return switch (n) {
            case "Instant" -> "Дата (ISO 8601)";
            case "Integer", "int" -> "Целое число";
            case "Long", "long" -> "Число (Long)";
            case "Boolean", "boolean" -> "Логическое значение";
            case "UUID" -> "UUID";
            case "Double", "BigDecimal" -> "Число";
            default -> n;
        };
    }

    private void validateRequestData(TransactionRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Элемент батча не может быть null");
        }

        var violations = validator.validate(request);

        if (!violations.isEmpty()) {
            List<ApiError.FieldErrorDetail> details = violations.stream()
                    .map(v -> ApiError.FieldErrorDetail.builder()
                            .field(v.getPropertyPath().toString())
                            .issue(v.getMessage())
                            .rejectedValue(v.getInvalidValue())
                            .build())
                    .toList();

            throw new ValidationException(details);
        }
    }
}
