package io.github.totalledzebra.expressionparser.instruction;

import io.github.totalledzebra.expressionparser.function.ParserFunction;

import java.math.BigDecimal;

public class Instruction {

    public Op opCode;
    public Operand<?> operand;

    public Instruction(Op opCode, ParserFunction operand) {
        this.opCode = opCode;
        this.operand = new FunctionOperand(operand);
    }

    public Instruction(Op opCode, BigDecimal operand) {
        this.opCode = opCode;
        this.operand = new ConstOperand(operand);
    }

    public Instruction(Op opCode, String operand) {
        this.opCode = opCode;
        this.operand = new VariableOperand(operand);
    }

    public Instruction(Op opCode) {
        this.opCode = opCode;
        this.operand = null;
    }

    @Override
    public String toString() {
        return opCode.name() + (operand != null ? " " + operand : "");
    }

}
