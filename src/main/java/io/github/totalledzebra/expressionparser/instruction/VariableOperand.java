package io.github.totalledzebra.expressionparser.instruction;

public class VariableOperand implements Operand<String> {

    public final String name;

    public VariableOperand(String name) {
        this.name = name;
    }

    @Override
    public String get() {
        return name;
    }

    @Override
    public String toString() {
        return "\"" + name + "\"";
    }

}
