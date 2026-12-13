import ch.obermuhlner.math.big.BigDecimalMath;
import io.github.totalledzebra.expressionparser.ExpressionParser;
import io.github.totalledzebra.expressionparser.function.MathFunction;
import io.github.totalledzebra.expressionparser.instruction.Instruction;

import java.math.BigDecimal;
import java.math.MathContext;

public class Main {

    public static BigDecimal calculate(double x, double y) {
        BigDecimal a = new BigDecimal(x);
        BigDecimal b = new BigDecimal(y);
        MathContext mc = new MathContext(100);
        return a.multiply(BigDecimalMath.pow(b, BigDecimal.valueOf(5), mc));
    }

    public static void main(String[] args) {

        try {

            MathFunction calc = new MathFunction("x * pow(y, 5.0)")
                .addParam("x")
                .addParam("y");

            long start = System.currentTimeMillis();
            for (int x = 0; x < 1000; x++) {
                for (int y = 0; y < 1000; y++) {
                    calc.evaluate(x, y);
                }
            }
            long end = System.currentTimeMillis();

            long start2 = System.currentTimeMillis();
            for (int x = 0; x < 1000; x++) {
                for (int y = 0; y < 1000; y++) {
                    calculate(x, y);
                }
            }
            long end2 = System.currentTimeMillis();

            System.out.println("Time: " + (end - start) + " ms");
            System.out.println("Time: " + (end2 - start2) + " ms");



            for (Instruction inst : calc.getInstructions()) {
                System.out.println(inst);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }


    }

}
