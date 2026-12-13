package io.github.totalledzebra.expressionparser;

import io.github.totalledzebra.expressionparser.function.ParserFunction;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class EvaluationContext {

    public final Map<String, BigDecimal> variables = new HashMap<>();
    public final Map<String, ParserFunction> functions = new HashMap<>();

    public void clear() {
        variables.clear();
        functions.clear();
    }

}
