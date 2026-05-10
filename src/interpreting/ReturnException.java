package interpreting;

import value.Value;

public class ReturnException extends RuntimeException {
    public final Value value;

    public ReturnException(Value value) {
        super(null, null, true, false);
        this.value = value;
    }
}