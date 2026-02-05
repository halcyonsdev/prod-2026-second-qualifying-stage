package main.dsl.ast;

import main.dsl.DslContext;

public record OrNode(Node left, Node right) implements Node {

    @Override
    public boolean evaluate(DslContext ctx) {
        return left.evaluate(ctx) || right.evaluate(ctx);
    }

    @Override
    public String toNormalizedString(int parentPriority) {
        String content = left.toNormalizedString(1) + " OR " + right.toNormalizedString(1);
        return parentPriority > 1 ? "(" + content + ")" : content;
    }

    @Override
    public int countNodes() {
        return left.countNodes() + 1 + right.countNodes();
    }
}
