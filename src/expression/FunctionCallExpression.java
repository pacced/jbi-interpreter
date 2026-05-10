package expression;

import java.util.List;

public record FunctionCallExpression(String functionName, List<Expression> args) implements Expression {
}