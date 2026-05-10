package interpreting;

import expression.*;
import func.Function;
import func.FunctionResolver;
import operator.Operator;
import statement.*;
import value.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Interpreter {
    private final Map<String, Value> environment;

    public Interpreter(Map<String, Value> environment){
        this.environment = environment;
    }

    public Interpreter(){
        this.environment = new HashMap<>();
    }

    public Value interpret(Expression expr) {
        return switch (expr) {
            case IntegerExpression(int value) -> new IntegerValue(value);
            case BoolExpression(boolean value) -> new BoolValue(value);
            case VariableExpression(String name) -> {
                if (!environment.containsKey(name)) {
                    throw new RuntimeException("Undefined variable: " + name);
                }
                yield environment.get(name);
            }
            case BinaryExpression(Expression left, Operator op, Expression right) -> {
                Value interpLeft = interpret(left);
                Value interpRight = interpret(right);

                Function function = FunctionResolver.resolve(
                        op.symbol,
                        List.of(interpLeft, interpRight)
                );

                yield function.invoke(List.of(interpLeft, interpRight));
            }
            case UnaryExpression(Operator op, Expression operand) -> {
                Value value = interpret(operand);
                Function function = FunctionResolver.resolve(op.symbol, List.of(value));
                yield function.invoke(List.of(value));
            }

            case FunctionCallExpression(String name, List<Expression> args) -> {
                Value callee = environment.get(name);

                if (!(callee instanceof FunctionValue(List<String> parameters, BlockStatement body, Map<String, Value> closure))) {
                    throw new RuntimeException("'" + name + "' is not a function");
                }

                if (args.size() != parameters.size()) {
                    throw new RuntimeException("'" + name + "' expects " + parameters.size() + " arguments, got " + args.size());
                }

                Map<String, Value> executionEnv = new HashMap<>(closure);
                for (int i = 0; i < parameters.size(); i++) {
                    executionEnv.put(parameters.get(i), interpret(args.get(i)));
                }

                Interpreter callInterpreter = new Interpreter(executionEnv);

                try {
                    callInterpreter.execute(body);
                    yield new VoidValue();
                } catch (ReturnException e) {
                    yield e.value;
                }
            }
        };
    }

    public void execute(Statement stmt) {
        switch (stmt) {
            case AssignmentStatement(String name, Expression value) -> {
                Value result = interpret(value);
                environment.put(name, result);
            }

            case ExpressionStatement(Expression expression) -> {
                interpret(expression);
            }

            case ReturnStatement(Optional<Expression> value) -> {
                Value result = value.map(this::interpret).orElse(new VoidValue());
                throw new ReturnException(result);
            }

            case IfStatement(
                    Expression condition, BlockStatement thenBody,
                    Optional<BlockStatement> elseBody
            ) -> {
                Value conditionValue = interpret(condition);

                if (!(conditionValue instanceof BoolValue(boolean b))) {
                    throw new RuntimeException("If condition must be a boolean");
                }

                if (b) {
                    execute(thenBody);
                } else {
                    elseBody.ifPresent(this::execute);
                }
            }

            case WhileStatement(Expression condition, BlockStatement body) -> {
                while (true) {
                    Value conditionValue = interpret(condition);

                    if (!(conditionValue instanceof BoolValue(boolean b))) {
                        throw new RuntimeException("While condition must be a boolean");
                    }

                    if (!b) {
                        break;
                    }

                    execute(body);
                }
            }

            case BlockStatement(List<Statement> statements) -> {
                for (Statement s : statements) {
                    execute(s);
                }
            }

            case FunctionDefinitionStatement(String name, List<String> parameterNames, BlockStatement body) -> {
                Map<String, Value> closure = new HashMap<>(environment);
                FunctionValue function = new FunctionValue(parameterNames, body, closure);

                closure.put(name, function);
                environment.put(name, function);
            }
        }
    }

    public Map<String, Value> getEnvironment() {
        return environment;
    }
}
