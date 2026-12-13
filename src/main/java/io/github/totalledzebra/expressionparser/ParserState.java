package io.github.totalledzebra.expressionparser;

import io.github.totalledzebra.expressionparser.instruction.Instructions;

public class ParserState {

    public Instructions instructions = new Instructions();
    public String expression;
    public int pos = 0;

    public ParserState(String expression) {
        this.expression = expression;
    }

    public char peek() {
        return pos < expression.length() ? expression.charAt(pos) : '\0';
    }

    public char advance() {
        return expression.charAt(pos++);
    }

    public boolean expect(String expected) {

        skipWhitespace();

        if (expression.startsWith(expected, pos)) {
            pos += expected.length();
            return true;
        }

        return false;
    }

    public void skipWhitespace() {
        while (Character.isWhitespace(peek())) {
            pos++;
        }
    }

}
