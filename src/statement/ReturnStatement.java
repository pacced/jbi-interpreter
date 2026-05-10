package statement;

import expression.Expression;

import java.util.Optional;

public record ReturnStatement(Optional<Expression> value) implements Statement {
}