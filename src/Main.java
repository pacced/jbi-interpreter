import module java.base;
import interpreting.Interpreter;
import interpreting.ReturnException;
import lexing.Lexer;
import lexing.Token;
import parsing.Parser;
import statement.Statement;
import type.BooleanType;
import type.IntegerType;
import value.Value;

public class Main {
    static void main() {
        Scanner scanner = new Scanner(System.in);
        Interpreter interpreter = new Interpreter();

        IO.println("Enter statements (Enter 'exit' to exit'):");

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();

            if (line.equals("exit")) {
                break;
            }

            if (line.equals("dump")) {
                printVariables(interpreter);
                continue;
            }

            if (line.equals("clrvars")) {
                interpreter.getEnvironment().clear();
                continue;
            }

            if (line.isEmpty()) {
                continue;
            }

            try {
                Lexer lexer = new Lexer(line);
                List<Token> tokens = lexer.lex();

                Parser parser = new Parser(tokens);
                List<Statement> statements = parser.parseProgram();

                for (Statement statement : statements) {
                    interpreter.execute(statement);
                }
            } catch (ReturnException e) {
                IO.println("Error: 'return' used outside of a function");
            } catch (Exception e) {
                IO.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printVariables(Interpreter interpreter) {
        var env = interpreter.getEnvironment();

        for (var keyValue : env.entrySet()) {
            String variableName = keyValue.getKey();
            Value variableValue = keyValue.getValue();

            if (variableValue.getType() != IntegerType.INSTANCE &&
                    variableValue.getType() != BooleanType.INSTANCE) {
                continue;
            }

            IO.println(variableName + ": " + variableValue.toDisplayString());
        }
    }
}