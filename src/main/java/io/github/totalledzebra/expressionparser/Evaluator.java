package io.github.totalledzebra.expressionparser;

import ch.obermuhlner.math.big.BigDecimalMath;
import io.github.totalledzebra.expressionparser.function.ParserFunction;
import io.github.totalledzebra.expressionparser.instruction.*;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;

public class Evaluator {

    public static BigDecimal evaluate(Instructions instructions, Map<String, BigDecimal> variables) {
        return evaluate(instructions, variables, null, 10);
    }

    public static BigDecimal evaluate(Instructions instructions, Map<String, BigDecimal> variables, Map<String, ParserFunction> functions, int precision) {

        Deque<BigDecimal> stack = new ArrayDeque<>();
        MathContext mc = new MathContext(precision, RoundingMode.HALF_UP);

        for (Instruction inst : instructions) {
            switch (inst.opCode) {
                case PUSH_CONST -> stack.push(((ConstOperand) inst.operand).get());
                case LOAD_VAR -> {
                    VariableOperand operand = (VariableOperand) inst.operand;
                    BigDecimal var = variables.getOrDefault(operand.get(), ExpressionParser.GLOBAL_VARIABLES.get(operand.get()));
                    if (var == null) {
                        throw new RuntimeException("Unknown variable: " + operand.get());
                    }
                    stack.push(var);
                }
                case ADD -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(a.add(b, mc));
                }
                case SUB -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(a.subtract(b, mc));
                }
                case MUL -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(a.multiply(b, mc));
                }
                case DIV -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    try {
                        stack.push(a.divide(b, RoundingMode.UNNECESSARY));
                    } catch (ArithmeticException e) {
                        int scale = Math.max(a.scale(), b.scale()) + precision;
                        stack.push(a.divide(b, scale, RoundingMode.HALF_UP).stripTrailingZeros());
                    }
                }
                case MOD -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(a.remainder(b, mc));
                }
                case POW -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(BigDecimalMath.pow(a, b, mc));
                }
                case NEG -> stack.push(stack.pop().negate());
                case NOT -> {
                    BigDecimal a = stack.pop();
                    stack.push(a.equals(BigDecimal.ZERO) ? BigDecimal.ONE : BigDecimal.ZERO);
                }
                case FACT -> {
                    BigDecimal n = stack.pop();
                    stack.push(BigDecimalMath.factorial(n, mc));
                }
                case EQUALS -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(a.compareTo(b) == 0 ? BigDecimal.ONE : BigDecimal.ZERO);
                }
                case EQUALS_NOT -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(a.compareTo(b) != 0 ? BigDecimal.ONE : BigDecimal.ZERO);
                }
                case LESS_THAN -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(a.compareTo(b) < 0 ? BigDecimal.ONE : BigDecimal.ZERO);
                }
                case LESS_EQUALS -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(a.compareTo(b) <= 0 ? BigDecimal.ONE : BigDecimal.ZERO);
                }
                case GREATER_THAN -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(a.compareTo(b) > 0 ? BigDecimal.ONE : BigDecimal.ZERO);
                }
                case GREATER_EQUALS -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    stack.push(a.compareTo(b) >= 0 ? BigDecimal.ONE : BigDecimal.ZERO);
                }
                case AND -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    boolean aTrue = !a.equals(BigDecimal.ZERO);
                    boolean bTrue = !b.equals(BigDecimal.ZERO);
                    stack.push((aTrue && bTrue) ? BigDecimal.ONE : BigDecimal.ZERO);
                }
                case OR -> {
                    BigDecimal b = stack.pop();
                    BigDecimal a = stack.pop();
                    boolean aTrue = !a.equals(BigDecimal.ZERO);
                    boolean bTrue = !b.equals(BigDecimal.ZERO);
                    stack.push((aTrue || bTrue) ? BigDecimal.ONE : BigDecimal.ZERO);
                }
                case CALL_FUNC -> {
                    FunctionOperand operand = (FunctionOperand) inst.operand;
                    ParserFunction func = operand.get();

                    // Determine argument count based on function type
                    int argCount = (func != null) ? func.paramCount : func.params.size();

                    // 1. Pop arguments in reverse order
                    BigDecimal[] args = new BigDecimal[argCount];
                    for (int i = argCount - 1; i >= 0; i--) {
                        args[i] = stack.pop();
                    }

                    // 2. Handle Built-in Function
                    if (func.function != null) {
                        stack.push(func.function.evaluate(args));
                    }
                    // 3. Handle User-Defined Function
                    else if (func.instructions != null) {
                        HashMap<String, BigDecimal> localVariables = new HashMap<>(variables);

                        for (int i = 0; i < func.params.size(); i++) {
                            String paramName = func.params.get(i);
                            localVariables.put(paramName, args[i]);
                        }

                        BigDecimal result = Evaluator.evaluate(func.instructions, localVariables, functions, precision);
                        stack.push(result);
                    } else {
                        throw new RuntimeException("Function '" + func.name + "' has no instructions or built-in body.");
                    }
                }

                default -> throw new IllegalStateException("Unsupported opcode: " + inst.opCode);
            }
        }

        return stack.pop();
    }

}
