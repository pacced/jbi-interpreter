package statement;

import java.util.List;

public record BlockStatement(List<Statement> statements) implements Statement {
}