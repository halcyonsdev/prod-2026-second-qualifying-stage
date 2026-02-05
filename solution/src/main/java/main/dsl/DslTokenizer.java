package main.dsl;

import main.exception.DslErrorCode;
import main.exception.DslException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DslTokenizer {

    private static final Pattern TOKEN_PATTERN = Pattern.compile(
            "(\\d+\\.\\d+)|" +
                    "(\\d+)|" +
                    "('[^']*')|" +
                    "(>=|<=|!=)|" +
                    "([><=\\(\\)])|" +
                    "([a-zA-Z][a-zA-Z0-9._]*)",
            Pattern.CASE_INSENSITIVE
    );

    public static List<String> tokenize(String input) {
        List<String> tokens = new ArrayList<>();
        Matcher matcher = TOKEN_PATTERN.matcher(input);

        int lastEnd = 0;

        while (matcher.find()) {
            String gap = input.substring(lastEnd, matcher.start()).trim();

            if (!gap.isEmpty()) {
                throw new DslException(
                        DslErrorCode.DSL_PARSE_ERROR,
                        "Неизвестный символ или последовательность",
                        lastEnd,
                        gap
                );
            }

            tokens.add(matcher.group());
            lastEnd = matcher.end();
        }

        String tail = input.substring(lastEnd).trim();
        if (!tail.isEmpty()) {
            throw new DslException(
                    DslErrorCode.DSL_PARSE_ERROR,
                    "Ошибка в конце выражения",
                    lastEnd,
                    tail
            );
        }

        return tokens;
    }
}
