package value;

import type.BooleanType;
import type.Type;

public record BoolValue(boolean value) implements Value {
    @Override
    public Type getType() {
        return BooleanType.INSTANCE;
    }

    @Override
    public String toDisplayString() {
        return String.valueOf(value);
    }
}