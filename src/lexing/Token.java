package lexing;

public record Token(TokenType type, String text, int line) {
}
