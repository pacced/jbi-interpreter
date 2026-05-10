package func;

import operator.Operator;
import value.Value;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FunctionResolver {
    public static Function resolve(String name, List<Value> args) {
        ParameterSignature signature = new ParameterSignature(
                args.stream().map(Value::getType).toList()
        );

        boolean isOperator = Arrays.stream(Operator.values())
                                   .anyMatch(op -> op.symbol.equals(name));

        if (isOperator) {
            return resolveOperator(name, signature, args);
        } else {
            return resolveFunction(name, signature, args);
        }
    }

    private static Function resolveOperator(String name, ParameterSignature signature, List<Value> args) {
        List<Function> candidates = new ArrayList<>();

        for (Value arg : args) {
            Function found = arg.getType().findFunction(name, signature);
            if (found != null && !candidates.contains(found)) {
                candidates.add(found);
            }
        }

        if (candidates.size() > 1) {
            throw new RuntimeException("Conflicting definitions of '" + name + "' for signature " + signature);
        }

        if (candidates.isEmpty()) {
            throw new RuntimeException("No definition of '" + name + "' for signature " + signature);
        }

        return candidates.get(0);
    }

    private static Function resolveFunction(String name, ParameterSignature signature, List<Value> args) {
        Value receiver = args.get(0);
        Function found = receiver.getType().findFunction(name, signature);

        if (found == null) {
            throw new RuntimeException("No definition of '" + name + "' on type "
                                               + receiver.getType().name + " for signature " + signature);
        }

        return found;
    }
}
