package statement;

import expression.Expression;

public record AssignmentStatement(String name, Expression value) implements Statement {
}