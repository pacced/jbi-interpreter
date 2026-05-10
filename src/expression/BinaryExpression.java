package expression;

import operator.Operator;

public record BinaryExpression(Expression left, Operator op, Expression right) implements Expression {
}
