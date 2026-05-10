package parsing;

import expression.*;
import lexing.Token;
import lexing.TokenType;
import operator.Operator;
import statement.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class Parser {
    private final List<Token> tokens;
    private int currentIndex = 0;

    private static final List<Set<TokenType>> LEVELS = List.of(
            Set.of(TokenType.OR),
            Set.of(TokenType.AND),
            Set.of(TokenType.EQUAL_EQUAL, TokenType.NOT_EQUAL,
                   TokenType.LESS, TokenType.LESS_EQUAL,
                   TokenType.GREATER, TokenType.GREATER_EQUAL),
            Set.of(TokenType.PLUS, TokenType.MINUS),
            Set.of(TokenType.ASTERISK, TokenType.SLASH)
    );

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<Statement> parseProgram() {
        List<Statement> statements = new ArrayList<>();

        skipSeparators();

        while (currentToken().type() != TokenType.EOF) {
            statements.add(parseStatement());
            skipSeparators();
        }

        return statements;
    }

    public Statement parseStatement() {
        Token current = currentToken();

        if (current.type() == TokenType.IDENTIFIER && peek(1).type() == TokenType.EQUAL) {
            String name = current.text();
            currentIndex += 2;

            Expression value = parseLevel(0);

            return new AssignmentStatement(name, value);
        }

        switch (current.type()) {
            case IF:
                return parseIf();

            case WHILE:
                return parseWhile();

            case RETURN:
                currentIndex++;

                Token returnToken = currentToken();
                boolean isVoid = returnToken.type() == TokenType.NEWLINE
                        || returnToken.type() == TokenType.COMMA
                        || returnToken.type() == TokenType.RBRACE
                        || returnToken.type() == TokenType.EOF;

                if (isVoid) {
                    return new ReturnStatement(Optional.empty());
                } else {
                    return new ReturnStatement(Optional.of(parseExpression()));
                }

            case FUN:
                return parseFunctionDefinition();
        }

        Expression expr = parseLevel(0);
        return new ExpressionStatement(expr);
    }

    public Expression parseExpression() {
        return parseLevel(0);
    }

    private Expression parseLevel(int level) {
        if (level == LEVELS.size()) {
            return parsePrimary();
        }

        Expression left = parseLevel(level + 1);

        var currentToken = currentToken();
        var currentLevel = LEVELS.get(level);

        while (currentLevel.contains(currentToken.type())) {
            Operator op = tokenTypeToOperator(currentToken.type());
            currentIndex++;
            Expression right = parseLevel(level + 1);
            left = new BinaryExpression(left, op, right);

            currentToken = currentToken();
        }

        return left;
    }

    private Expression parsePrimary() {
        Token token = currentToken();

        if (token.type() == TokenType.IDENTIFIER) {
            currentIndex++;
            if (currentToken().type() == TokenType.LPAREN) {
                return parseFunctionCall(token.text());
            }

            return new VariableExpression(token.text());
        }

        switch (token.type()) {
            case NUMBER:
                currentIndex++;
                return new IntegerExpression(Integer.parseInt(token.text()));

            case NOT:
                currentIndex++;
                Expression notOperand = parsePrimary();
                return new UnaryExpression(Operator.NOT, notOperand);

            case MINUS:
                currentIndex++;
                Expression negateOperand = parsePrimary();
                return new UnaryExpression(Operator.SUBTRACT, negateOperand);

            case LPAREN:
                currentIndex++;
                Expression expression = parseExpression();
                if (currentToken().type() != TokenType.RPAREN) {
                    throw new SyntaxException("Expected closing ')'", currentToken().line());
                }
                currentIndex++;
                return expression;

            case TRUE:
                currentIndex++;
                return new BoolExpression(true);

            case FALSE:
                currentIndex++;
                return new BoolExpression(false);
        }

        throw new SyntaxException("Unexpected token: " + token.type() + "(" + token.text() + ")", token.line());
    }

    private Statement parseIf() {
        currentIndex++;

        Expression condition = parseExpression();

        if (currentToken().type() != TokenType.THEN) {
            throw new SyntaxException("Expected 'then' after if condition", currentToken().line());
        }
        currentIndex++;

        BlockStatement thenBody = parseBlock(currentToken().type() == TokenType.LBRACE ?
                                                     BlockContext.BRACE :
                                                     BlockContext.IF_BRANCH
        );

        Optional<BlockStatement> elseBody = Optional.empty();

        if (currentToken().type() == TokenType.ELSE) {
            currentIndex++;
            elseBody = Optional.of(parseBlock(currentToken().type() == TokenType.LBRACE ?
                                                      BlockContext.BRACE :
                                                      BlockContext.IF_BRANCH
            ));
        }

        return new IfStatement(condition, thenBody, elseBody);
    }

    private Statement parseWhile() {
        currentIndex++;

        Expression condition = parseExpression();

        if (currentToken().type() != TokenType.DO) {
            throw new SyntaxException("Expected 'do' after while condition", currentToken().line());
        }
        currentIndex++;

        BlockStatement body = parseBlock(currentToken().type() == TokenType.LBRACE ?
                                                 BlockContext.BRACE :
                                                 BlockContext.WHILE_BODY);

        return new WhileStatement(condition, body);
    }

    private Statement parseFunctionDefinition() {
        currentIndex++;

        if (currentToken().type() != TokenType.IDENTIFIER) {
            throw new SyntaxException("Expected function name after 'fun'", currentToken().line());
        }
        String name = currentToken().text();
        currentIndex++;

        if (currentToken().type() != TokenType.LPAREN) {
            throw new SyntaxException("Expected '(' after function name", currentToken().line());
        }
        currentIndex++;

        List<String> parameters = new ArrayList<>();
        while (currentToken().type() != TokenType.RPAREN) {
            if (currentToken().type() != TokenType.IDENTIFIER) {
                throw new SyntaxException("Expected parameter name", currentToken().line());
            }
            parameters.add(currentToken().text());
            currentIndex++;

            if (currentToken().type() == TokenType.COMMA) {
                currentIndex++;
                if (currentToken().type() == TokenType.RPAREN) {
                    throw new SyntaxException("Trailing comma in parameter list", currentToken().line());
                }
            }
        }
        currentIndex++;

        if (currentToken().type() != TokenType.LBRACE) {
            throw new SyntaxException("Expected '{' after parameter list", currentToken().line());
        }

        BlockStatement body = parseBlock(BlockContext.BRACE);

        return new FunctionDefinitionStatement(name, parameters, body);
    }

    private Expression parseFunctionCall(String name) {
        currentIndex++;

        List<Expression> args = new ArrayList<>();
        while (currentToken().type() != TokenType.RPAREN) {
            args.add(parseExpression());
            if (currentToken().type() == TokenType.COMMA) {
                currentIndex++;
                if (currentToken().type() == TokenType.RPAREN) {
                    throw new SyntaxException("Trailing comma in argument list", currentToken().line());
                }
            }
        }
        currentIndex++;

        return new FunctionCallExpression(name, args);
    }

    private BlockStatement parseBlock(BlockContext context) {
        List<Statement> statements = new ArrayList<>();

        switch (context) {
            case BRACE -> {
                currentIndex++;
                skipSeparators();
                while (currentToken().type() != TokenType.RBRACE) {
                    statements.add(parseStatement());
                    skipSeparators();
                }
                currentIndex++;
            }
            case IF_BRANCH -> {
                statements.add(parseStatement());
            }
            case WHILE_BODY -> {
                statements.add(parseStatement());
                while (currentToken().type() == TokenType.COMMA) {
                    currentIndex++;
                    statements.add(parseStatement());
                }
            }
        }

        return new BlockStatement(statements);
    }

    private Token currentToken() {
        return tokens.get(currentIndex);
    }

    private Token peek(int offset) {
        return tokens.get(currentIndex + offset);
    }

    private void skipSeparators() {
        while (currentToken().type() == TokenType.NEWLINE ||
                currentToken().type() == TokenType.COMMA) {
            currentIndex++;
        }
    }

    private Operator tokenTypeToOperator(TokenType tokenType) {
        return switch (tokenType) {
            case PLUS -> Operator.ADD;
            case MINUS -> Operator.SUBTRACT;
            case ASTERISK -> Operator.MULTIPLY;
            case SLASH -> Operator.DIVIDE;
            case AND -> Operator.AND;
            case OR -> Operator.OR;
            case NOT -> Operator.NOT;
            case EQUAL_EQUAL -> Operator.EQUAL_EQUAL;
            case NOT_EQUAL -> Operator.NOT_EQUAL;
            case LESS -> Operator.LESS;
            case LESS_EQUAL -> Operator.LESS_EQUAL;
            case GREATER -> Operator.GREATER;
            case GREATER_EQUAL -> Operator.GREATER_EQUAL;
            default -> throw new SyntaxException("Not an operator: " + tokenType, currentToken().line());
        };
    }

    private enum BlockContext {
        BRACE,
        IF_BRANCH,
        WHILE_BODY
    }
}
