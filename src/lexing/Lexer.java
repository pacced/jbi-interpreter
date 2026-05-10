package lexing;

import java.util.ArrayList;
import java.util.List;

public class Lexer {
    private final String source;
    private int currentIndex = 0;
    private int currentLine = 1;

    public Lexer(String source) {
        this.source = source;
    }

    public List<Token> lex() {
        List<Token> tokens = new ArrayList<>();

        while (currentIndex < source.length()) {
            char c = source.charAt(currentIndex);

            if (c == '\n') {
                tokens.add(new Token(TokenType.NEWLINE, "\n", currentLine));
                currentLine++;
                currentIndex++;
                continue;
            }

            if (Character.isWhitespace(c)) {
                currentIndex++;
                continue;
            }

            if (Character.isDigit(c)) {
                tokens.add(lexNumber());
                continue;
            }

            if (Character.isLetter(c)) {
                tokens.add(lexIdentifier());
                continue;
            }

            switch (c) {
                case '+':
                    tokens.add(new Token(TokenType.PLUS, "+", currentLine));
                    currentIndex++;
                    break;

                case '-':
                    tokens.add(new Token(TokenType.MINUS, "-", currentLine));
                    currentIndex++;
                    break;

                case '*':
                    tokens.add(new Token(TokenType.ASTERISK, "*", currentLine));
                    currentIndex++;
                    break;

                case '/':
                    tokens.add(new Token(TokenType.SLASH, "/", currentLine));
                    currentIndex++;
                    break;

                case '=':
                    if (peek(1) == '=') {
                        tokens.add(new Token(TokenType.EQUAL_EQUAL, "==", currentLine));
                        currentIndex += 2;
                    } else {
                        tokens.add(new Token(TokenType.EQUAL, "=", currentLine));
                        currentIndex++;
                    }
                    break;

                case ',':
                    tokens.add(new Token(TokenType.COMMA, ",", currentLine));
                    currentIndex++;
                    break;

                case '&':
                    if (peek(1) == '&') {
                        tokens.add(new Token(TokenType.AND, "&&", currentLine));
                        currentIndex += 2;
                    } else {
                        throw new LexingException("Unexpected character: &", currentLine);
                    }
                    break;

                case '|':
                    if (peek(1) == '|') {
                        tokens.add(new Token(TokenType.OR, "||", currentLine));
                        currentIndex += 2;
                    } else {
                        throw new LexingException("Unexpected character: |" + c, currentLine);
                    }
                    break;

                case '!':
                    if (peek(1) == '=') {
                        tokens.add(new Token(TokenType.NOT_EQUAL, "!=", currentLine));
                        currentIndex += 2;
                    } else {
                        tokens.add(new Token(TokenType.NOT, "!", currentLine));
                        currentIndex++;
                    }
                    break;

                case '<':
                    if (peek(1) == '=') {
                        tokens.add(new Token(TokenType.LESS_EQUAL, "<=", currentLine));
                        currentIndex += 2;
                    } else {
                        tokens.add(new Token(TokenType.LESS, "<", currentLine));
                        currentIndex++;
                    }
                    break;

                case '>':
                    if (peek(1) == '=') {
                        tokens.add(new Token(TokenType.GREATER_EQUAL, ">=", currentLine));
                        currentIndex += 2;
                    } else {
                        tokens.add(new Token(TokenType.GREATER, ">", currentLine));
                        currentIndex++;
                    }
                    break;

                case '{':
                    tokens.add(new Token(TokenType.LBRACE, "{", currentLine));
                    currentIndex++;
                    break;

                case '}':
                    tokens.add(new Token(TokenType.RBRACE, "}", currentLine));
                    currentIndex++;
                    break;

                case '(':
                    tokens.add(new Token(TokenType.LPAREN, "(", currentLine));
                    currentIndex++;
                    break;

                case ')':
                    tokens.add(new Token(TokenType.RPAREN, ")", currentLine));
                    currentIndex++;
                    break;

                default:
                    throw new LexingException("Unexpected character: " + c, currentLine);
            }
        }

        tokens.add(new Token(TokenType.EOF, "", currentLine));
        return tokens;
    }

    private Token lexNumber() {
        int startIndex = currentIndex;

        while (currentIndex < source.length()) {
            char c = source.charAt(currentIndex);

            if (Character.isDigit(c)) {
                currentIndex++;
            } else {
                break;
            }
        }

        return new Token(TokenType.NUMBER, source.substring(startIndex, currentIndex), currentLine);
    }

    private Token lexIdentifier() {
        int startIndex = currentIndex;

        while (currentIndex < source.length()) {
            char c = source.charAt(currentIndex);

            if (c == '_' || Character.isLetterOrDigit(c)) {
                currentIndex++;
            } else {
                break;
            }
        }

        String text = source.substring(startIndex, currentIndex);

        TokenType tokenType = switch (text) {
            case "if" -> TokenType.IF;
            case "then" -> TokenType.THEN;
            case "else" -> TokenType.ELSE;
            case "while" -> TokenType.WHILE;
            case "do" -> TokenType.DO;
            case "fun" -> TokenType.FUN;
            case "return" -> TokenType.RETURN;
            case "true" -> TokenType.TRUE;
            case "false" -> TokenType.FALSE;
            default -> TokenType.IDENTIFIER;
        };

        return new Token(tokenType, text, currentLine);
    }

    private char peek() {
        return source.charAt(currentIndex);
    }

    private char peek(int offset) {
        return source.charAt(currentIndex + offset);
    }

}
