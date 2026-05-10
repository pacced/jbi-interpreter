package type;

import func.Function;
import func.FunctionSignature;
import func.ParameterSignature;
import operator.Operator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class Type {
    public final String name;
    private final Map<String, Map<ParameterSignature, Function>> definedFunctions = new HashMap<>();

    public Type(String name) {
        this.name = name;
    }

    public void defineFunction(String functionName, FunctionSignature signature, Function function) {
        for (Operator op : Operator.values()) {
            if (op.symbol.equals(functionName)) {
                throw new IllegalArgumentException("Use defineOperator for operators: " + functionName);
            }
        }

        registerFunction(functionName, signature, function);
    }

    public void defineOperator(Operator operator, FunctionSignature signature, Function function, boolean symmetric) {
        int arity = signature.parameterSignature().parameterTypes().size();

        if (arity != 1 && arity != 2) {
            throw new IllegalArgumentException("Operator arity must either be 1 or 2, found: " + arity);
        }

        registerFunction(operator.symbol, signature, function);

        if (arity == 2 && symmetric) {
            Type firstType = signature.parameterSignature().parameterTypes().get(0);
            Type secondType = signature.parameterSignature().parameterTypes().get(1);

            if (firstType != secondType) {

                ParameterSignature flippedParamSignature = new ParameterSignature(
                        List.of(
                                firstType,
                                secondType
                        )
                );

                FunctionSignature flippedFunctionSignature = new FunctionSignature(
                        flippedParamSignature,
                        signature.returnType()
                );

                Function flippedFunc = args -> function.invoke(List.of(args.get(1), args.get(0)));

                registerFunction(operator.symbol, flippedFunctionSignature, flippedFunc);
            }
        }
    }

    private void registerFunction(String name, FunctionSignature signature, Function function) {
        Map<ParameterSignature, Function> overloads = definedFunctions
                .computeIfAbsent(name, _ -> new HashMap<>());

        if (overloads.containsKey(signature.parameterSignature())) {
            throw new RuntimeException("Conflicting definition of '" + name + "' for signature " + signature);
        }

        overloads.put(signature.parameterSignature(), function);
    }

    public Function findFunction(String name, ParameterSignature signature) {
        Map<ParameterSignature, Function> overloads = definedFunctions.get(name);

        if (overloads == null) {
            return null;
        }

        return overloads.get(signature);
    }
}
