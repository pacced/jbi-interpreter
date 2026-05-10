package statement;

import expression.Expression;

public record ExpressionStatement(Expression expression) implements Statement {
}
