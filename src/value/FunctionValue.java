package value;

import statement.BlockStatement;
import type.FunctionType;
import type.Type;

import java.util.List;
import java.util.Map;

public record FunctionValue(List<String> parameterNames, BlockStatement body, Map<String, Value> closure) implements Value {
    @Override
    public String toString() {
        // prevents infinite recursion for the cases where the function is recursive
        return "FunctionValue[parameters=" + parameterNames + ", body=" + body + "]";
    }

    @Override
    public Type getType() {
        return FunctionType.INSTANCE;
    }

    @Override
    public String toDisplayString() {
        return "<function>";
    }
}
