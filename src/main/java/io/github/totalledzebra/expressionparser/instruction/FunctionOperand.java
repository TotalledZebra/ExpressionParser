package io.github.totalledzebra.expressionparser.instruction;

import io.github.totalledzebra.expressionparser.function.ParserFunction;

public class FunctionOperand implements Operand<ParserFunction> {

    private final ParserFunction function;

    public FunctionOperand(ParserFunction function) {
        this.function = function;
    }

    @Override
    public ParserFunction get() {
        return this.function;
    }

    @Override
    public String toString() {
        return function.name;
    }

}
