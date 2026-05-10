package parsing;

public class SyntaxException extends RuntimeException {
    public final int lineNumber;

    public SyntaxException(String message, int lineNumber) {
        super("Line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }
}
