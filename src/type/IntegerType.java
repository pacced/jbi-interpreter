package type;

import func.FunctionSignature;
import func.ParameterSignature;
import operator.Operator;
import value.BoolValue;
import value.IntegerValue;

import java.util.List;

public final class IntegerType extends Type {
    public static final IntegerType INSTANCE = new IntegerType();

    private IntegerType() {
        super("Integer");

        FunctionSignature intUnaryOp = new FunctionSignature(
                new ParameterSignature(List.of(this)),
                this
        );

        FunctionSignature intBinaryOp = new FunctionSignature(
                new ParameterSignature(List.of(this, this)),
                this
        );

        FunctionSignature intComparison = new FunctionSignature(
                new ParameterSignature(List.of(this, this)),
                BooleanType.INSTANCE
        );

        defineOperator(Operator.SUBTRACT, intUnaryOp, args ->{
            IntegerValue operand = (IntegerValue) args.get(0);
            return new IntegerValue(-operand.value());
        }, false);

        defineOperator(Operator.ADD, intBinaryOp, args -> {
            IntegerValue left = (IntegerValue) args.get(0);
            IntegerValue right = (IntegerValue) args.get(1);

            return new IntegerValue(left.value() + right.value());
        }, true);

        defineOperator(Operator.SUBTRACT, intBinaryOp, args -> {
            IntegerValue left = (IntegerValue) args.get(0);
            IntegerValue right = (IntegerValue) args.get(1);

            return new IntegerValue(left.value() - right.value());
        }, false);

        defineOperator(Operator.MULTIPLY, intBinaryOp, args -> {
            IntegerValue left = (IntegerValue) args.get(0);
            IntegerValue right = (IntegerValue) args.get(1);

            return new IntegerValue(left.value() * right.value());
        }, true);

        defineOperator(Operator.DIVIDE, intBinaryOp, args -> {
            IntegerValue left = (IntegerValue) args.get(0);
            IntegerValue right = (IntegerValue) args.get(1);

            if (right.value() == 0) {
                throw new RuntimeException("Division by zero");
            }

            return new IntegerValue(left.value() / right.value());
        }, false);


        // COMPARISON
        defineOperator(Operator.EQUAL_EQUAL, intComparison, args -> {
            IntegerValue left = (IntegerValue) args.get(0);
            IntegerValue right = (IntegerValue) args.get(1);
            return new BoolValue(left.value() == right.value());
        }, true);

        defineOperator(Operator.NOT_EQUAL, intComparison, args -> {
            IntegerValue left = (IntegerValue) args.get(0);
            IntegerValue right = (IntegerValue) args.get(1);
            return new BoolValue(left.value() != right.value());
        }, true);

        defineOperator(Operator.LESS, intComparison, args -> {
            IntegerValue left = (IntegerValue) args.get(0);
            IntegerValue right = (IntegerValue) args.get(1);
            return new BoolValue(left.value() < right.value());
        }, false);

        defineOperator(Operator.LESS_EQUAL, intComparison, args -> {
            IntegerValue left = (IntegerValue) args.get(0);
            IntegerValue right = (IntegerValue) args.get(1);
            return new BoolValue(left.value() <= right.value());
        }, false);

        defineOperator(Operator.GREATER, intComparison, args -> {
            IntegerValue left = (IntegerValue) args.get(0);
            IntegerValue right = (IntegerValue) args.get(1);
            return new BoolValue(left.value() > right.value());
        }, false);

        defineOperator(Operator.GREATER_EQUAL, intComparison, args -> {
            IntegerValue left = (IntegerValue) args.get(0);
            IntegerValue right = (IntegerValue) args.get(1);
            return new BoolValue(left.value() >= right.value());
        }, false);
    }
}
