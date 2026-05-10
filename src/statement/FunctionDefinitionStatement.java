package statement;

import java.util.List;

public record FunctionDefinitionStatement(String name, List<String> parameterNames, BlockStatement body) implements Statement {
}
