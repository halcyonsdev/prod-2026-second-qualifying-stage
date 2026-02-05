package main.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.dsl.DslValidatorService;
import main.dto.fraud.DslValidateResponse;
import main.dto.fraud.FraudRuleRequest;
import main.dto.fraud.FraudRuleResponse;
import main.dto.fraud.FraudRuleUpdateRequest;
import main.entity.FraudRule;
import main.exception.BusinessException;
import main.exception.ErrorCode;
import main.mapper.FraudRuleMapper;
import main.repository.FraudRuleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FraudRuleService {

    private final FraudRuleRepository ruleRepository;
    private final FraudRuleMapper ruleMapper;
    private final DslValidatorService dslValidatorService;

    public FraudRuleResponse create(FraudRuleRequest request) {
        ensureNameIsUnique(null, request.getName());

        String dslToSave = getNormalizedDslIfPossible(request.getDslExpression());

        FraudRule rule = ruleMapper.toEntity(request);
        request.setDslExpression(dslToSave);

        FraudRule savedRule = ruleRepository.save(rule);
        log.info("Создано новое правило: {} (ID: {})", savedRule.getName(), savedRule.getId());

        return ruleMapper.toResponse(savedRule);
    }

    private String getNormalizedDslIfPossible(String dsl) {
        if (dsl == null) {
            return null;
        }

        var res = dslValidatorService.validate(dsl);
        return res.getIsValid() ? res.getNormalizedExpression() : dsl;
    }

    public DslValidateResponse validateDsl(String expression) {
        log.debug("Запрос на валидацию DSL: {}", expression);
        return dslValidatorService.validate(expression);
    }

    public List<FraudRuleResponse> getAll() {
        List<FraudRule> rules = ruleRepository.findAllByOrderByPriorityAscIdAsc();
        log.debug("Запрошен список всех правил. Найдено: {}", rules.size());
        return ruleMapper.toResponseList(rules);
    }

    public FraudRuleResponse getById(UUID ruleId) {
        return ruleMapper.toResponse(findById(ruleId));
    }

    private FraudRule findById(UUID ruleId) {
        return ruleRepository.findById(ruleId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Правило не найдено"));
    }

    public void delete(UUID ruleId) {
        FraudRule rule = findById(ruleId);

        if (rule.getEnabled()) {
            rule.setEnabled(false);
            ruleRepository.save(rule);
            log.info("Правило антифрода '{}' (ID: {}) деактивировано", rule.getName(), rule.getId());
        } else {
            log.debug("Правило '{}' уже было деактивировано", rule.getName());
        }
    }

    public FraudRuleResponse update(UUID ruleId, FraudRuleUpdateRequest request) {
        FraudRule rule = findById(ruleId);

        if (request.getName().isPresent()) {
            ensureNameIsUnique(ruleId, request.getName().get());
        }

        String normalizedDsl = null;

        if (request.getDslExpression().isPresent()) {
            normalizedDsl = getNormalizedDslIfPossible(request.getDslExpression().get());
        }

        applyUpdate(rule, request, normalizedDsl);

        log.info("Правило антифрода обновлено: {}", rule.getName());
        return ruleMapper.toResponse(ruleRepository.save(rule));
    }

    private void ensureNameIsUnique(UUID currentId, String name) {
        ruleRepository.findByName(name).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new BusinessException(ErrorCode.RULE_NAME_ALREADY_EXISTS,
                        Map.of("field", "name", "rejectedValue", name));
            }
        });
    }

    private void applyUpdate(FraudRule rule, FraudRuleUpdateRequest request, String normalizedDsl) {
        request.getName().ifPresent(rule::setName);
        request.getDescription().ifPresent(rule::setDescription);
        request.getEnabled().ifPresent(rule::setEnabled);
        request.getPriority().ifPresent(rule::setPriority);

        if (normalizedDsl != null) {
            rule.setDslExpression(normalizedDsl);
        }
    }
}
