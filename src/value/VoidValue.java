package value;

import type.Type;
import type.VoidType;

public record VoidValue() implements Value {
    @Override
    public Type getType() {
        return VoidType.INSTANCE;
    }

    @Override
    public String toDisplayString() {
        return "void";
    }
}