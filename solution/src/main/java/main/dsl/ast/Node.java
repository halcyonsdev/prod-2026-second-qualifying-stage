package main.dsl.ast;

import main.dsl.DslContext;

public interface Node {

    boolean evaluate(DslContext ctx);
    String toNormalizedString(int parentPriority);
    int countNodes();
}
