package main.dsl;

import main.dsl.ast.*;
import main.exception.DslErrorCode;
import main.exception.DslException;

import java.util.List;

public class DslParser {

    private final List<String> tokens;
    private int pos = 0;
    private int nodeCount = 0;

    public DslParser(List<String> tokens) {
        this.tokens = tokens;
    }

    public Node parse() {
        Node node = parseExpression();

        if (pos < tokens.size()) {
            throw new DslException(DslErrorCode.DSL_PARSE_ERROR, "Лишние символы в конце", pos, tokens.get(pos));
        }

        return node;
    }

    private Node parseExpression() {
        Node node = parseTerm();

        while (matchIgnoreCase("OR")) {
            count();
            node = new OrNode(node, parseTerm());
        }

        return node;
    }

    private Node parseTerm() {
        Node node = parseFactor();

        while (matchIgnoreCase("AND")) {
            count();
            node = new AndNode(node, parseFactor());
        }

        return node;
    }

    private Node parseFactor() {
        if (matchIgnoreCase("NOT")) {
            return new NotNode(parseFactor());
        }

        if (match("(")) {
            Node node = parseExpression();
            consume(")");
            return node;
        }

        return parseComparison();
    }

    private boolean matchIgnoreCase(String expected) {
        if (pos < tokens.size() && tokens.get(pos).equalsIgnoreCase(expected)) {
            pos++;
            return true;
        }

        return false;
    }

    private boolean match(String expected) {
        if (pos < tokens.size() && tokens.get(pos).equals(expected)) {
            pos++;
            return true;
        }

        return false;
    }

    private Node parseComparison() {
        count();
        String field = consume();

        if (field.equalsIgnoreCase("AND") ||
                field.equalsIgnoreCase("OR") ||
                field.equalsIgnoreCase("NOT") ||
                field.equals("(") || field.equals(")")) {
            throw new DslException(
                    DslErrorCode.DSL_PARSE_ERROR,
                    "Ожидалось имя поля, получен оператор: " + field,
                    pos - 1,
                    field
            );
        }

        String op = consume();
        String val = consume();

        return new ComparisonNode(field, op, val);
    }

    private void consume(String expected) {
        if (!consume().equalsIgnoreCase(expected)) {
            throw new DslException(DslErrorCode.DSL_PARSE_ERROR, "Ожидалось: " + expected, pos, "");
        }
    }

    private String consume() {
        if (pos >= tokens.size()) {
            throw new DslException(DslErrorCode.DSL_PARSE_ERROR, "Неожиданный конец выражения", pos, "");
        }

        return tokens.get(pos++);
    }

    private void count() {
        if (++nodeCount > 100) {
            throw new DslException(DslErrorCode.DSL_TOO_COMPLEX, "Слишком сложно");
        }
    }
}
