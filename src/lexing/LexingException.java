package lexing;


public class LexingException extends RuntimeException {
    public final int lineNumber;

    public LexingException(String message, int lineNumber) {
        super("Line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }
}