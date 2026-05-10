package expression;

public sealed interface Expression permits
        IntegerExpression,
        BoolExpression,
        VariableExpression,
        UnaryExpression,
        BinaryExpression,
        FunctionCallExpression {
}