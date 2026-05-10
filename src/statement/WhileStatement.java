package statement;

import expression.Expression;

public record WhileStatement(Expression condition, BlockStatement blockBody) implements Statement {
}