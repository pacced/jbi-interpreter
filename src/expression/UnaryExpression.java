package expression;

import operator.Operator;

public record UnaryExpression(Operator op, Expression operand) implements Expression {
}
