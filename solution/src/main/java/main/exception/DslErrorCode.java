package main.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DslErrorCode {

    DSL_PARSE_ERROR("Синтаксическая ошибка в выражении"),
    DSL_INVALID_FIELD("Указано несуществующее поле"),
    DSL_INVALID_OPERATOR("Оператор неприменим к данному типу значения"),
    DSL_UNSUPPORTED_TIER("Используемые возможности DSL еще не поддерживаются"),
    DSL_TOO_COMPLEX("Выражение слишком сложное (превышен лимит в 100 узлов)");

    private final String defaultMessage;
}
