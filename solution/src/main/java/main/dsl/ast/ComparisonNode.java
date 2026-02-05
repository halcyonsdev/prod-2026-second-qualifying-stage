package main.dsl.ast;

import main.dsl.DslContext;
import main.exception.DslErrorCode;
import main.exception.DslException;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;

public record ComparisonNode(String field, String operator, String value) implements Node {

    private static final Set<String> VALID_FIELDS = Set.of("amount", "currency", "merchantId", "ipAddress", "deviceId", "user.age", "user.region");
    private static final Set<String> NUMERIC_FIELDS = Set.of("amount", "user.age");

    public ComparisonNode {
        if (!VALID_FIELDS.contains(field)) {
            throw new DslException(DslErrorCode.DSL_INVALID_FIELD, "Неизвестное поле: " + field);
        }

        boolean isNumeric = NUMERIC_FIELDS.contains(field);
        boolean isStringLiteral = value.startsWith("'");

        if (!isNumeric && !Set.of("=", "!=").contains(operator)) {
            throw new DslException(DslErrorCode.DSL_INVALID_OPERATOR, "Строки поддерживают только = и !=");
        }

        if (isNumeric && isStringLiteral) {
            throw new DslException(DslErrorCode.DSL_INVALID_OPERATOR, "Поле " + field + " ожидает число");
        }

        if (!isNumeric && !isStringLiteral) {
            throw new DslException(DslErrorCode.DSL_INVALID_OPERATOR,
                    "Строковое поле " + field + " не может сравниваться с числом (значение должно быть в кавычках)");
        }

        if (isNumeric) {
            try { new BigDecimal(value); }
            catch (Exception e) { throw new DslException(DslErrorCode.DSL_PARSE_ERROR, "Неверный формат числа: " + value); }
        }
    }

    @Override
    public boolean evaluate(DslContext ctx) {
        Object fieldValue = getFieldValue(ctx);

        if (fieldValue == null) {
            return false;
        }

        if (NUMERIC_FIELDS.contains(field)) {
            BigDecimal numericValue = convertToNumeric(fieldValue);
            if (numericValue == null) {
                return false;
            }
            return compareNumbers(numericValue, new BigDecimal(value));
        }

        String stringLiteral = value.substring(1, value.length() - 1);
        String stringFieldValue = fieldValue.toString();

        return switch (operator) {
            case "=" -> Objects.equals(stringFieldValue, stringLiteral);
            case "!=" -> !Objects.equals(stringFieldValue, stringLiteral);
            default -> false;
        };
    }

    private Object getFieldValue(DslContext ctx) {
        return switch (field) {
            case "amount" -> ctx.getAmount();
            case "currency" -> ctx.getCurrency();
            case "merchantId" -> ctx.getMerchantId();
            case "ipAddress" -> ctx.getIpAddress();
            case "deviceId" -> ctx.getDeviceId();
            case "user.age" -> ctx.getUserAge();
            case "user.region" -> ctx.getUserRegion();
            default -> null;
        };
    }

    private BigDecimal convertToNumeric(Object fieldValue) {
        if (fieldValue instanceof BigDecimal bd) {
            return bd;
        } else if (fieldValue instanceof Integer i) {
            return new BigDecimal(i);
        } else if (fieldValue instanceof Double d) {
            return BigDecimal.valueOf(d);
        } else if (fieldValue instanceof Float f) {
            return BigDecimal.valueOf(f);
        }
        return null;
    }

    private boolean compareNumbers(BigDecimal a, BigDecimal b) {
        int res = a.compareTo(b);
        return switch (operator) {
            case ">" -> res > 0;
            case ">=" -> res >= 0;
            case "<" -> res < 0;
            case "<=" -> res <= 0;
            case "=" -> res == 0;
            case "!=" -> res != 0;
            default -> false;
        };
    }

    @Override
    public String toNormalizedString(int parentPriority) {
        return field + " " + operator + " " + value;
    }

    @Override
    public int countNodes() {
        return 1;
    }
}
