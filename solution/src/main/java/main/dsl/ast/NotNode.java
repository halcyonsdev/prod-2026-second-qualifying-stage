package main.dsl.ast;

import main.dsl.DslContext;

public record NotNode(Node inner) implements Node {

    @Override
    public boolean evaluate(DslContext ctx) {
        return !inner.evaluate(ctx);
    }

    @Override
    public String toNormalizedString(int parentPriority) {
        return "NOT " + inner.toNormalizedString(3);
    }

    @Override
    public int countNodes() {
        return inner.countNodes() + 1;
    }
}
