package io.github.totalledzebra.expressionparser.exception;

public class ParseException extends RuntimeException {

    private final String expression;
    private final int errorOffset;

    public ParseException(String message, String expression, int errorOffset) {
        super(message);
        this.expression = expression;
        this.errorOffset = errorOffset;
    }

    public String getExpression() {
        return expression;
    }

    public int getErrorOffset() {
        return errorOffset;
    }

}
