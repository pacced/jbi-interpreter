package value;

import type.Type;

public sealed interface Value permits
        BoolValue,
        FunctionValue,
        IntegerValue,
        VoidValue {
    Type getType();
    String toDisplayString();
}
