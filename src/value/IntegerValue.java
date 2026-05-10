package value;

import type.IntegerType;
import type.Type;

public record IntegerValue(int value) implements Value {
    @Override
    public Type getType() {
        return IntegerType.INSTANCE;
    }

    @Override
    public String toDisplayString() {
        return String.valueOf(value);
    }
}
