package io.github.totalledzebra.expressionparser;

import io.github.totalledzebra.expressionparser.function.ParserFunction;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;

public class MathParser {

    public static BigDecimal parse(String expression, EvaluationContext context, int precision) {
        expression = expression.trim();

        Matcher varMatcher = ExpressionParser.VARIABLE_PATTERN.matcher(expression);
        if (varMatcher.matches() && !expression.contains("(")) {
            ExpressionParser parser = new ExpressionParser().setPrecision(precision).setContext(context.functions, context.variables);
            Map.Entry<String, BigDecimal> var = parser.parseVariable(expression, context.variables, context.functions);
            if (var != null) {
                context.variables.put(var.getKey(), var.getValue());
                return var.getValue();
            }
        }

        Matcher funcMatcher = ExpressionParser.FUNCTION_PATTERN.matcher(expression);
        if (funcMatcher.matches()) {
            ExpressionParser parser = new ExpressionParser().setPrecision(precision).setContext(context.functions, context.variables);
            ParserFunction func = parser.parseFunction(expression);
            if (func != null) {
                context.functions.put(func.name, func);
                return null;
            }
        }

        ExpressionParser parser = new ExpressionParser().setPrecision(precision).setContext(context.functions, context.variables);
        ParserState state = parser.parse(expression);

        Map<String, BigDecimal> combinedVars = new HashMap<>(ExpressionParser.GLOBAL_VARIABLES);
        combinedVars.putAll(context.variables);

        Map<String, ParserFunction> combinedFuncs = new HashMap<>(ExpressionParser.GLOBAL_FUNCTIONS);
        combinedFuncs.putAll(context.functions);

        return Evaluator.evaluate(state.instructions, combinedVars, combinedFuncs, precision);
    }

}
