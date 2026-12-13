package io.github.totalledzebra.expressionparser.function;

import io.github.totalledzebra.expressionparser.Evaluator;
import io.github.totalledzebra.expressionparser.ExpressionParser;
import io.github.totalledzebra.expressionparser.instruction.Instructions;
import io.github.totalledzebra.expressionparser.ParserState;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a standalone mathematical function.
 * This class can be used to quickly create a function from a string expression.
 * The function can then be evaluated multiple times with different arguments.
 * In a way, this is syntactic sugar for parsing an expression and then evaluating it.
 */
public class MathFunction {

    private final Instructions instructions;
    private final ArrayList<String> params = new ArrayList<>();

    public MathFunction(String expression) {

        ExpressionParser parser = new ExpressionParser();

        ParserState state = parser.parse(expression);

        this.instructions = state.instructions;
    }

    public MathFunction addParam(String name) {
        params.add(name);
        return this;
    }

    public Instructions getInstructions() {
        return instructions;
    }

    public ArrayList<String> getParams() {
        return params;
    }

    /**
     * Evaluate the function with the given arguments.
     * <br>Note that this method requires the function to have defined parameters
     * to know which ones it needs to substitute whereas {@link #evaluate(Map)}
     * does not, as the map provides the variable names.
     * <br>This method converts the arguments to {@link BigDecimal}s and calls {@link #evaluate(Map)} with a temporary map.
     * @param args The arguments to evaluate the function with.
     * @return The result of the function.
     */
    public BigDecimal evaluate(double... args) {

        HashMap<String, BigDecimal> variables = new HashMap<>();

        for (int i = 0; i < params.size(); i++) {
            variables.put(params.get(i), BigDecimal.valueOf(args[i]));
        }

        return evaluate(variables);
    }

    /**
     * Evaluate the function with the given arguments.
     * <br>Note that this method requires the function to have defined parameters
     * to know which ones it needs to substitute whereas {@link #evaluate(Map)}
     * does not, as the map provides the variable names.
     * <br>This method converts the arguments to {@link BigDecimal}s and calls {@link #evaluate(Map)} with a temporary map.
     * @param args The arguments to evaluate the function with.
     * @return The result of the function.
     */
    public BigDecimal evaluate(BigDecimal... args) {

        Map<String, BigDecimal> variables = new HashMap<>();

        for (int i = 0; i < params.size(); i++) {
            variables.put(params.get(i), args[i]);
        }

        return evaluate(variables);
    }

    /**
     * Evaluate the function with the given variables.
     * @param variables The variables to evaluate the function with.
     * @return The result of the function.
     */
    public BigDecimal evaluate(Map<String, BigDecimal> variables) {
        return Evaluator.evaluate(instructions, variables);
    }

}
