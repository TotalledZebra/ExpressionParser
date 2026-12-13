package io.github.totalledzebra.expressionparser;

import io.github.totalledzebra.expressionparser.function.ParserFunction;
import io.github.totalledzebra.expressionparser.instruction.ConstOperand;
import io.github.totalledzebra.expressionparser.instruction.Instruction;
import io.github.totalledzebra.expressionparser.instruction.Instructions;
import io.github.totalledzebra.expressionparser.instruction.Op;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class ConstantFolder {

    public static Instructions fold(Instructions instructions, int precision) {
        Instructions optimized = new Instructions();
        Deque<Instruction> stack = new ArrayDeque<>();
        MathContext mc = new MathContext(precision, RoundingMode.HALF_UP);

        for (Instruction inst : instructions) {
            switch (inst.opCode) {
                case PUSH_CONST -> stack.push(inst);
                case CALL_FUNC -> {
                    ParserFunction func = extractFunction(inst);
                    int argCount = (func.function != null) ? func.paramCount : func.params.size();

                    if (hasOnlyConstants(stack, argCount)) {
                        BigDecimal[] args = new BigDecimal[argCount];
                        for (int i = argCount - 1; i >= 0; i--) {
                            args[i] = extractConstantValue(stack.pop());
                        }

                        BigDecimal result;
                        if (func.function != null) {
                            result = func.function.evaluate(args);
                        } else if (func.instructions != null) {
                            Map<String, BigDecimal> localVars = new HashMap<>();
                            for (int i = 0; i < func.params.size(); i++) {
                                localVars.put(func.params.get(i), args[i]);
                            }
                            result = Evaluator.evaluate(func.instructions, localVars, null, precision);
                        } else {
                            throw new RuntimeException("Function '" + func.name + "' has no instructions or built-in body.");
                        }

                        // Instruction constructor automatically wraps BigDecimal into a ConstOperand
                        stack.push(new Instruction(Op.PUSH_CONST, result));
                    } else {
                        flushStack(stack, optimized);
                        optimized.add(inst);
                    }
                }
                case ADD, SUB, MUL, DIV, MOD, POW, NEG, NOT, FACT,
                     EQUALS, EQUALS_NOT, LESS_THAN, LESS_EQUALS,
                     GREATER_THAN, GREATER_EQUALS, AND, OR -> {

                    int requiredArgs = getRequiredArguments(inst.opCode);

                    if (hasOnlyConstants(stack, requiredArgs)) {
                        BigDecimal[] args = new BigDecimal[requiredArgs];
                        for (int i = requiredArgs - 1; i >= 0; i--) {
                            args[i] = extractConstantValue(stack.pop());
                        }

                        BigDecimal result = evaluateOp(inst.opCode, args, mc);
                        stack.push(new Instruction(Op.PUSH_CONST, result));
                    } else {
                        flushStack(stack, optimized);
                        optimized.add(inst);
                    }
                }
                default -> {
                    flushStack(stack, optimized);
                    optimized.add(inst);
                }
            }
        }

        flushStack(stack, optimized);
        return optimized;
    }

    private static BigDecimal extractConstantValue(Instruction inst) {
        return ((ConstOperand) inst.operand).get();
    }

    private static ParserFunction extractFunction(Instruction inst) {
        // Assuming function operands can be extracted similarly or via casting
        Object operand = inst.operand;
        try {
            return (ParserFunction) operand.getClass().getMethod("get").invoke(operand);
        } catch (Exception e) {
            return (ParserFunction) operand;
        }
    }

    private static int getRequiredArguments(Op opCode) {
        return switch (opCode) {
            case NEG, NOT, FACT -> 1;
            case ADD, SUB, MUL, DIV, MOD, POW, EQUALS, EQUALS_NOT,
                 LESS_THAN, LESS_EQUALS, GREATER_THAN, GREATER_EQUALS,
                 AND, OR -> 2;
            default -> 999;
        };
    }

    private static boolean hasOnlyConstants(Deque<Instruction> stack, int count) {
        if (stack.size() < count) return false;
        int i = 0;
        for (Instruction inst : stack) {
            if (i >= count) break;
            if (inst.opCode != Op.PUSH_CONST) {
                return false;
            }
            i++;
        }
        return true;
    }

    private static BigDecimal evaluateOp(Op opCode, BigDecimal[] args, MathContext mc) {
        return switch (opCode) {
            case ADD -> args[0].add(args[1], mc);
            case SUB -> args[0].subtract(args[1], mc);
            case MUL -> args[0].multiply(args[1], mc);
            case DIV -> args[0].divide(args[1], mc);
            case MOD -> args[0].remainder(args[1], mc);
            case POW -> ch.obermuhlner.math.big.BigDecimalMath.pow(args[0], args[1], mc);
            case NEG -> args[0].negate();
            case NOT -> args[0].equals(BigDecimal.ZERO) ? BigDecimal.ONE : BigDecimal.ZERO;
            case FACT -> ch.obermuhlner.math.big.BigDecimalMath.factorial(args[0], mc);
            case EQUALS -> args[0].compareTo(args[1]) == 0 ? BigDecimal.ONE : BigDecimal.ZERO;
            case EQUALS_NOT -> args[0].compareTo(args[1]) != 0 ? BigDecimal.ONE : BigDecimal.ZERO;
            case LESS_THAN -> args[0].compareTo(args[1]) < 0 ? BigDecimal.ONE : BigDecimal.ZERO;
            case LESS_EQUALS -> args[0].compareTo(args[1]) <= 0 ? BigDecimal.ONE : BigDecimal.ZERO;
            case GREATER_THAN -> args[0].compareTo(args[1]) > 0 ? BigDecimal.ONE : BigDecimal.ZERO;
            case GREATER_EQUALS -> args[0].compareTo(args[1]) >= 0 ? BigDecimal.ONE : BigDecimal.ZERO;
            case AND -> (!args[0].equals(BigDecimal.ZERO) && !args[1].equals(BigDecimal.ZERO)) ? BigDecimal.ONE : BigDecimal.ZERO;
            case OR -> (!args[0].equals(BigDecimal.ZERO) || !args[1].equals(BigDecimal.ZERO)) ? BigDecimal.ONE : BigDecimal.ZERO;
            default -> throw new UnsupportedOperationException("Unsupported op for folding: " + opCode);
        };
    }

    private static void flushStack(Deque<Instruction> stack, Instructions optimized) {
        while (!stack.isEmpty()) {
            optimized.addLast(stack.pollLast());
        }
    }
}