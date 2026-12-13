package io.github.totalledzebra.expressionparser.function;

import java.math.BigDecimal;

@FunctionalInterface
public interface BuiltinFunction {

    BigDecimal evaluate(BigDecimal... args);

}
