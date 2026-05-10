package statement;

import expression.Expression;

import java.util.Optional;

public record IfStatement(Expression condition, BlockStatement thenBody, Optional<BlockStatement> elseBody) implements Statement {
}