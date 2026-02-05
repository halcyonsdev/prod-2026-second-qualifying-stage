package main.dsl;

import lombok.extern.slf4j.Slf4j;
import main.dsl.ast.Node;
import main.dto.fraud.DslValidateResponse;
import main.exception.DslErrorCode;
import main.exception.DslException;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DslValidatorService {

    public DslValidateResponse validate(String expression) {
        try {
            Node ast = parseToAst(expression);

            if (ast.countNodes() > 100) {
                throw new DslException(DslErrorCode.DSL_TOO_COMPLEX, "Выражение превышает 100 узлов");
            }

            String normalized = ast.toNormalizedString(0);

            return DslValidateResponse.builder()
                    .isValid(true)
                    .normalizedExpression(normalized)
                    .errors(List.of())
                    .build();

        } catch (DslException ex) {
            return buildError(ex);

        } catch (Exception e) {
            return buildError(new DslException(DslErrorCode.DSL_PARSE_ERROR, "Ошибка синтаксиса", 0, ""));
        }
    }

    private Node parseToAst(String expression) {
        List<String> tokens = DslTokenizer.tokenize(expression);
        return new DslParser(tokens).parse();
    }

    private DslValidateResponse buildError(DslException ex) {
        return DslValidateResponse.builder()
                .isValid(false)
                .errors(List.of(DslValidateResponse.DslErrorDetail.builder()
                        .code(ex.getDslErrorCode().name())
                        .message(ex.getMessage())
                        .position(ex.getPosition())
                        .near(ex.getNear())
                        .build()))
                .build();
    }

    public boolean evaluate(String expression, DslContext ctx) {
        try {
            Node ast = parseToAst(expression);
            return ast.evaluate(ctx);
        } catch (Exception ex) {
            log.error("Ошибка при выполнении правила: {}", expression);
            return false;
        }
    }
}
