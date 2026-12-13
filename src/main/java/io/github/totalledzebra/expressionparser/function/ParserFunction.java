package io.github.totalledzebra.expressionparser.function;

import io.github.totalledzebra.expressionparser.instruction.Instructions;

import java.util.ArrayList;

public class ParserFunction {

    public String name;
    public ArrayList<String> params = new ArrayList<>();
    public int paramCount;
    public Instructions instructions;
    public BuiltinFunction function;

}
