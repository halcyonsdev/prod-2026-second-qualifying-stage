package main.dsl.ast;

import main.dsl.DslContext;

public record AndNode(Node left, Node right) implements Node {

    @Override
    public boolean evaluate(DslContext ctx) {
        return left.evaluate(ctx) && right.evaluate(ctx);
    }

    @Override
    public String toNormalizedString(int parentPriority) {
        String content = left.toNormalizedString(2) + " AND " + right.toNormalizedString(2);
        return parentPriority > 2 ? "(" + content + ")" : content;
    }

    @Override
    public int countNodes() {
        return left.countNodes() + 1 + right.countNodes();
    }
}
