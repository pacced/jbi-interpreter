package type;

public final class FunctionType extends Type {
    public static final FunctionType INSTANCE = new FunctionType();

    private FunctionType() {
        super("Function");
    }
}
