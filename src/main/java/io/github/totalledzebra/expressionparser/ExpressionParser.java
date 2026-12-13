package io.github.totalledzebra.expressionparser;

import ch.obermuhlner.math.big.BigDecimalMath;
import io.github.totalledzebra.expressionparser.exception.ParseException;
import io.github.totalledzebra.expressionparser.function.BuiltinFunction;
import io.github.totalledzebra.expressionparser.function.ParserFunction;
import io.github.totalledzebra.expressionparser.instruction.Instruction;
import io.github.totalledzebra.expressionparser.instruction.Op;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExpressionParser {

    public static BigDecimal E = BigDecimalMath.exp(BigDecimal.ONE, new MathContext(256, RoundingMode.HALF_EVEN));
    public static BigDecimal PI = BigDecimalMath.pi(new MathContext(256, RoundingMode.HALF_EVEN));

    public static final HashMap<String, ParserFunction> GLOBAL_FUNCTIONS = new HashMap<>();
    public static final HashMap<String, BigDecimal> GLOBAL_VARIABLES = new HashMap<>();

    static void addBuiltinFunction(String name, int paramCount, BuiltinFunction function) {
        ParserFunction parserFunction = new ParserFunction();
        parserFunction.name = name;
        parserFunction.paramCount = paramCount;
        parserFunction.function = function;
        GLOBAL_FUNCTIONS.put(name, parserFunction);
    }

    public Map<String, ParserFunction> contextFunctions = new HashMap<>();
    public Map<String, BigDecimal> contextVariables = new HashMap<>();

    public ExpressionParser setContext(Map<String, ParserFunction> functions, Map<String, BigDecimal> variables) {
        this.contextFunctions = functions;
        this.contextVariables = variables;
        return this;
    }

    public ParserFunction getFunction(String name) {
        return GLOBAL_FUNCTIONS.getOrDefault(name, contextFunctions.get(name));
    }

    public BigDecimal getVariable(String name) {
        return GLOBAL_VARIABLES.getOrDefault(name, contextVariables.get(name));
    }

    public static BigDecimal ncr(BigDecimal n, BigDecimal r) {

        if (n.signum() < 0 || r.signum() < 0) {
            throw new IllegalArgumentException("n and r must be non-negative");
        }

        if (r.compareTo(n) > 0) {
            throw new IllegalArgumentException("r must be less than or equal to n");
        }

        MathContext mc = new MathContext(100, RoundingMode.HALF_UP);

        BigDecimal nFact = BigDecimalMath.factorial(n, mc);
        BigDecimal rFact = BigDecimalMath.factorial(r, mc);
        BigDecimal nmrFact = BigDecimalMath.factorial(n.subtract(r, mc), mc);

        BigDecimal denominator = rFact.multiply(nmrFact, mc);

        return nFact.divide(denominator, mc);
    }

    public static BigDecimal npr(BigDecimal n, BigDecimal r) {

        if (r.signum() < 0 || n.signum() < 0) {
            throw new IllegalArgumentException("n and r must be non-negative");
        }

        if (r.compareTo(n) > 0) {
            throw new IllegalArgumentException("r must be less than or equal to n");
        }

        MathContext mc = new MathContext(100, RoundingMode.HALF_UP);

        return BigDecimalMath.factorial(n, mc).divide(BigDecimalMath.factorial(n.subtract(r), mc), mc);
    }

    public static BigDecimal gcd(BigDecimal op1, BigDecimal op2) {

        if (op1.signum() == 0) {
            return op2.abs();
        }

        if (op2.signum() == 0) {
            return op1.abs();
        }

        BigDecimal a = op1.abs();
        BigDecimal b = op2.abs();

        while (b.signum() != 0) {
            BigDecimal temp = a.remainder(b);
            a = b;
            b = temp;
        }

        return a;
    }

    public static BigDecimal lcm(BigDecimal op1, BigDecimal op2, MathContext mc) {
        return op1.multiply(op2).abs().divide(gcd(op1, op2), mc);
    }

    static {

        GLOBAL_VARIABLES.put("pi", PI);
        GLOBAL_VARIABLES.put("e", E);

        MathContext mc = new MathContext(256, RoundingMode.HALF_EVEN);

        addBuiltinFunction("fact", 1, args -> BigDecimalMath.factorial(args[0], mc));
        addBuiltinFunction("sqrt", 1, args -> BigDecimalMath.sqrt(args[0], mc));
        addBuiltinFunction("nroot", 2, args -> BigDecimalMath.root(args[0], args[1], mc));
        addBuiltinFunction("sin", 1, args -> BigDecimalMath.sin(args[0], mc));
        addBuiltinFunction("cos", 1, args -> BigDecimalMath.cos(args[0], mc));
        addBuiltinFunction("tan", 1, args -> BigDecimalMath.tan(args[0], mc));
        addBuiltinFunction("asin", 1, args -> BigDecimalMath.asin(args[0], mc));
        addBuiltinFunction("acos", 1, args -> BigDecimalMath.acos(args[0], mc));
        addBuiltinFunction("atan", 1, args -> BigDecimalMath.atan(args[0], mc));
        addBuiltinFunction("sinh", 1, args -> BigDecimalMath.sinh(args[0], mc));
        addBuiltinFunction("cosh", 1, args -> BigDecimalMath.cosh(args[0], mc));
        addBuiltinFunction("tanh", 1, args -> BigDecimalMath.tanh(args[0], mc));
        addBuiltinFunction("asinh", 1, args -> BigDecimalMath.asinh(args[0], mc));
        addBuiltinFunction("acosh", 1, args -> BigDecimalMath.acosh(args[0], mc));
        addBuiltinFunction("atanh", 1, args -> BigDecimalMath.atanh(args[0], mc));
        addBuiltinFunction("abs", 1, args -> args[0].abs());
        addBuiltinFunction("ceil", 1, args -> args[0].setScale(0, RoundingMode.CEILING));
        addBuiltinFunction("floor", 1, args -> args[0].setScale(0, RoundingMode.FLOOR));
        addBuiltinFunction("round", 1, args -> args[0].setScale(0, RoundingMode.HALF_EVEN));
        addBuiltinFunction("cot", 1, args -> BigDecimalMath.cot(args[0], mc));
        addBuiltinFunction("acot", 1, args -> BigDecimalMath.acot(args[0], mc));
        addBuiltinFunction("acoth", 1, args -> BigDecimalMath.acoth(args[0], mc));
        addBuiltinFunction("coth", 1, args -> BigDecimalMath.coth(args[0], mc));
        addBuiltinFunction("rad", 1, args -> BigDecimalMath.toRadians(args[0], mc));
        addBuiltinFunction("deg", 1, args -> BigDecimalMath.toDegrees(args[0], mc));
        addBuiltinFunction("exp", 1, args -> BigDecimalMath.exp(args[0], mc));
        addBuiltinFunction("log", 2, args -> {

            BigDecimal x = BigDecimalMath.log(args[0], mc);
            BigDecimal b = BigDecimalMath.log(args[1], mc);

            return x.divide(b, mc);
        });
        addBuiltinFunction("ln", 1, args -> BigDecimalMath.log(args[0], mc));
        addBuiltinFunction("log2", 1, args -> BigDecimalMath.log2(args[0], mc));
        addBuiltinFunction("log10", 1, args -> BigDecimalMath.log10(args[0], mc));
        addBuiltinFunction("gcd", 2, args -> gcd(args[0], args[1]));
        addBuiltinFunction("lcm", 2, args -> lcm(args[0], args[1], mc));
        addBuiltinFunction("min", 2, args -> args[0].compareTo(args[1]) < 0 ? args[0] : args[1]);
        addBuiltinFunction("max", 2, args -> args[0].compareTo(args[1]) > 0 ? args[0] : args[1]);
        addBuiltinFunction("npr", 2, args -> npr(args[0], args[1]));
        addBuiltinFunction("ncr", 2, args -> ncr(args[0], args[1]));
        addBuiltinFunction("pow", 2, args -> BigDecimalMath.pow(args[0], args[1], mc));
    }

    private int precision = 10;

    public ExpressionParser setPrecision(int precision) {
        this.precision = precision;
        return this;
    }

    public ExpressionParser addFunction(String name, ParserFunction function) {
        GLOBAL_FUNCTIONS.put(name, function);
        return this;
    }

    private BigDecimal parseNumber(ParserState state) {

        state.skipWhitespace();

        double value = 0;

        while (Character.isDigit(state.peek())) {
            value = value * 10 + (state.advance() - '0');
        }

        if (state.peek() == '.') {

            state.advance();

            double place = 0.1;

            while (Character.isDigit(state.peek())) {
                value += (state.advance() - '0') * place;
                place *= 0.1;
            }
        }

        return BigDecimal.valueOf(value);
    }

    private String parseIdentifier(ParserState state) {

        state.skipWhitespace();

        StringBuilder name = new StringBuilder();

        while (Character.isLetterOrDigit(state.peek()) || state.peek() == '_' || state.peek() == '.') {
            name.append(state.advance());
        }

        return name.toString();
    }

    private int parseArguments(ParserState state) throws ParseException {

        int argCount = 0;

        state.skipWhitespace();

        if (state.expect(")")) {
            return argCount;
        }

        do {
            parseExpression(state);
            argCount++;
        } while (state.expect(","));

        if (!state.expect(")")) {
            throw new ParseException("Expected ')'", state.expression, state.pos);
        }

        return argCount;
    }

    private void parsePrimary(ParserState state) throws ParseException {

        state.skipWhitespace();

        if (state.expect("(")) {
            parseExpression(state);
            if (!state.expect(")")) {
                throw new ParseException("Expected ')", state.expression, state.pos);
            }
            return;
        }

        if (Character.isDigit(state.peek())) {
            BigDecimal value = parseNumber(state);
            state.instructions.add(new Instruction(Op.PUSH_CONST, value));
            return;
        }

        if (Character.isLetter(state.peek())) {

            String name = parseIdentifier(state);

            state.skipWhitespace();

            if (state.expect("(")) {
                parseArguments(state);
                ParserFunction function = getFunction(name);
                if (function == null) {
                    throw new ParseException("Unknown function: " + name, state.expression, state.pos);
                }
                state.instructions.add(new Instruction(Op.CALL_FUNC, function));
            } else {
                state.instructions.add(new Instruction(Op.LOAD_VAR, name));
            }
            return;
        }

        throw new ParseException("Expected expression", state.expression, state.pos);
    }

    private void parseUnary(ParserState state) throws ParseException {
        if (state.expect("-")) {
            parseUnary(state);
            state.instructions.add(new Instruction(Op.NEG));
            return;
        }
        if (state.expect("+")) {
            parseUnary(state);
            return;
        }
        if (state.expect("!")) {
            parseUnary(state);
            state.instructions.add(new Instruction(Op.NOT));
            return;
        }
        parsePower(state);
    }

    private void parseFactorial(ParserState state) throws ParseException {
        parsePrimary(state);
        while (state.expect("!")) {
            state.instructions.add(new Instruction(Op.FACT));
        }
    }

    private void parsePower(ParserState state) throws ParseException {
        parseFactorial(state);
        if (state.expect("^")) {
            parseUnary(state);
            state.instructions.add(new Instruction(Op.POW));
        }
    }

    private void parseMultiplication(ParserState state) throws ParseException {
        parseUnary(state);
        while (true) {
            if (state.expect("*")) {
                parseUnary(state);
                state.instructions.add(new Instruction(Op.MUL));
            } else if (state.expect("/")) {
                parseUnary(state);
                state.instructions.add(new Instruction(Op.DIV));
            } else if (state.expect("%")) {
                parseUnary(state);
                state.instructions.add(new Instruction(Op.MOD));
            } else {
                return;
            }
        }
    }

    private void parseAddition(ParserState state) throws ParseException {
        parseMultiplication(state);
        while (true) {
            if (state.expect("+")) {
                parseMultiplication(state);
                state.instructions.add(new Instruction(Op.ADD));
            } else if (state.expect("-")) {
                parseMultiplication(state);
                state.instructions.add(new Instruction(Op.SUB));
            } else {
                return;
            }
        }

    }

    private void parseComparison(ParserState state) throws ParseException {

        parseAddition(state);

        if      (state.expect("<=")) { parseAddition(state); state.instructions.add(new Instruction(Op.LESS_EQUALS)); }
        else if (state.expect(">=")) { parseAddition(state); state.instructions.add(new Instruction(Op.GREATER_EQUALS)); }
        else if (state.expect("==")) { parseAddition(state); state.instructions.add(new Instruction(Op.EQUALS)); }
        else if (state.expect("!=")) { parseAddition(state); state.instructions.add(new Instruction(Op.EQUALS_NOT)); }
        else if (state.expect("<" )) { parseAddition(state); state.instructions.add(new Instruction(Op.LESS_THAN)); }
        else if (state.expect(">" )) { parseAddition(state); state.instructions.add(new Instruction(Op.GREATER_THAN)); }
    }

    private void parseAnd(ParserState state) throws ParseException {
        parseComparison(state);
        while (state.expect("&&")) {
            parseComparison(state);
            state.instructions.add(new Instruction(Op.AND));
        }
    }

    private void parseOr(ParserState state) throws ParseException {
        parseAnd(state);
        while (state.expect("||")) {
            parseAnd(state);
            state.instructions.add(new Instruction(Op.OR));
        }
    }

    // This method should always call the lowest priority parser to begin the chain
    private void parseExpression(ParserState state) throws ParseException {
        parseOr(state);
    }

    public ParserState parse(String expression) throws ParseException {

        ParserState state = new ParserState(expression);

        parseExpression(state);

        state.skipWhitespace();

        if (state.pos != expression.length()) {
            throw new ParseException("Unexpected character: " + state.peek(), expression, state.pos);
        }

        state.instructions = ConstantFolder.fold(state.instructions, 100);

        return state;
    }

    public static final Pattern FUNCTION_PATTERN = Pattern.compile("^\\s*(?<name>[a-zA-Z_]\\w*)\\s*\\((?<params>[^)]*)\\)\\s*=\\s*(?<body>.*)$");
    public static final Pattern VARIABLE_PATTERN = Pattern.compile("^\\s*(?<name>[a-zA-Z_]\\w*)\\s*=\\s*(?<body>.*)$");

    public ParserFunction parseFunction(String expression) throws ParseException {

        Matcher matcher = FUNCTION_PATTERN.matcher(expression);

        if (!matcher.matches()) {
            return null;
        }

        String name = matcher.group("name");
        String params = matcher.group("params");
        String body = matcher.group("body");

        ParserFunction function = new ParserFunction();
        function.name = name;

        String[] paramNames = params.split(",");

        for (String paramName : paramNames) {
            paramName = paramName.trim();
            if (!Character.isLetter(paramName.charAt(0)) && paramName.charAt(0) != '_') {
                return null;
            }
            function.params.add(paramName);
        }

        ParserState bodyState = new ParserState(body);

        parseExpression(bodyState);

        function.instructions = bodyState.instructions;

        return function;
    }

    public Map.Entry<String, BigDecimal> parseVariable(String expression, Map<String, BigDecimal> contextVars, Map<String, ParserFunction> contextFuncs) throws ParseException {
        Matcher matcher = VARIABLE_PATTERN.matcher(expression);
        if (!matcher.matches()) {
            return null;
        }

        String name = matcher.group("name");
        String body = matcher.group("body");

        ParserState bodyState = new ParserState(body);
        parseExpression(bodyState);

        // Merge context vars with globals so RHS can see previous session variables
        Map<String, BigDecimal> combinedVars = new HashMap<>(GLOBAL_VARIABLES);
        combinedVars.putAll(contextVars);

        Map<String, ParserFunction> combinedFuncs = new HashMap<>(GLOBAL_FUNCTIONS);
        combinedFuncs.putAll(contextFuncs);

        BigDecimal value = Evaluator.evaluate(bodyState.instructions, combinedVars, combinedFuncs, precision);

        return new AbstractMap.SimpleEntry<>(name, value);
    }
}
