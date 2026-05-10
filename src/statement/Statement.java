package statement;

public sealed interface Statement permits
        AssignmentStatement,
        ExpressionStatement,
        IfStatement,
        WhileStatement,
        BlockStatement,
        ReturnStatement,
        FunctionDefinitionStatement {
}