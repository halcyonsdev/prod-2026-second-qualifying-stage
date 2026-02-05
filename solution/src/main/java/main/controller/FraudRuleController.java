package main.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.dto.fraud.*;
import main.service.FraudRuleService;
import main.validation.ValidBody;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/fraud-rules")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class FraudRuleController {

    private final FraudRuleService ruleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FraudRuleResponse create(@ValidBody FraudRuleRequest request) {
        return ruleService.create(request);
    }

    @PostMapping("/validate")
    public DslValidateResponse validate(@ValidBody DslValidateRequest request) {
        return ruleService.validateDsl(request.getDslExpression());
    }

    @GetMapping
    public List<FraudRuleResponse> getAll() {
        return ruleService.getAll();
    }

    @GetMapping("/{id}")
    public FraudRuleResponse getById(@PathVariable UUID id) {
        return ruleService.getById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        ruleService.delete(id);
    }

    @PutMapping("/{id}")
    public FraudRuleResponse update(
            @PathVariable UUID id,
            @ValidBody FraudRuleUpdateRequest request
    ) {
        return ruleService.update(id, request);
    }
}
