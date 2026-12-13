package io.github.totalledzebra.expressionparser.instruction;

import java.math.BigDecimal;

public class ConstOperand implements Operand<BigDecimal> {

    public final BigDecimal value;

    public ConstOperand(BigDecimal value) {
        this.value = value;
    }

    @Override
    public BigDecimal get() {
        return this.value;
    }

    @Override
    public String toString() {
        return value.toString();
    }

}
