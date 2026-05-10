package type;

import func.FunctionSignature;
import func.ParameterSignature;
import operator.Operator;
import value.BoolValue;

import java.util.List;

public final class BooleanType extends Type {
    public static final BooleanType INSTANCE = new BooleanType();

    private BooleanType(){
        super("Boolean");

        ParameterSignature boolBinary = new ParameterSignature(List.of(this, this));
        ParameterSignature boolUnary = new ParameterSignature(List.of(this));

        defineOperator(Operator.EQUAL_EQUAL, new FunctionSignature(boolBinary, this), args -> {
            BoolValue left = (BoolValue) args.get(0);
            BoolValue right = (BoolValue) args.get(1);
            return new BoolValue(left.value() == right.value());
        }, true);

        defineOperator(Operator.NOT_EQUAL, new FunctionSignature(boolBinary, this), args -> {
            BoolValue left = (BoolValue) args.get(0);
            BoolValue right = (BoolValue) args.get(1);
            return new BoolValue(left.value() != right.value());
        }, true);

        defineOperator(Operator.AND, new FunctionSignature(boolBinary, this), args -> {
            BoolValue left = (BoolValue) args.get(0);
            BoolValue right = (BoolValue) args.get(1);
            return new BoolValue(left.value() && right.value());
        }, true);

        defineOperator(Operator.OR, new FunctionSignature(boolBinary, this), args -> {
            BoolValue left = (BoolValue) args.get(0);
            BoolValue right = (BoolValue) args.get(1);
            return new BoolValue(left.value() || right.value());
        }, true);

        defineOperator(Operator.NOT, new FunctionSignature(boolUnary, this), args -> {
            BoolValue operand = (BoolValue) args.get(0);
            return new BoolValue(!operand.value());
        }, false);
    }
}
