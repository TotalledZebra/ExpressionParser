package io.github.totalledzebra.expressionparser.instruction;

public enum Op {

    PUSH_CONST, LOAD_VAR,
    ADD, SUB, DIV, MUL, MOD, POW, NEG, FACT,
    EQUALS, EQUALS_NOT, LESS_THAN, LESS_EQUALS, GREATER_THAN, GREATER_EQUALS,
    AND, OR, NOT,
    CALL_FUNC

}
