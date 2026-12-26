package procalculator.engine;

import java.util.ArrayList;
import procalculator.ast.AstUtils;
import procalculator.ast.Expression;

public class NumericalEngine {
    public static ArrayList<Double> findRoots(Expression f, double minRange, double maxRange) {
        Expression df = f.derive();
        ArrayList<Double> answers = new ArrayList<>();
        int steps = 1000;
        double step = (maxRange - minRange) / steps;
        for (int s = 0; s <= steps; s++) {
            double startX = minRange + s * step;
            double x = startX;
            for (int j = 0; j < 50; j++) {
                double fx = f.evaluate(x);
                double dx = df.evaluate(x);
                if (Double.isNaN(dx) || Double.isInfinite(dx) || Double.isNaN(fx) || Double.isInfinite(fx)
                        || Math.abs(dx) < (Math.pow(10, -8))) {
                    break;
                }
                double nextx = x - (fx / dx);
                if (Math.abs((nextx - x)) < Math.pow(10, -8)) {
                    x = nextx;
                    break;
                } else {
                    x = nextx;
                }
            }
            double finalFx = f.evaluate(x);
            double finalDx = df.evaluate(x);
            if (Math.abs(finalFx) < Math.pow(10, -3)
                    || (!Double.isNaN(finalFx / finalDx) && Math.abs(finalFx / finalDx) < Math.pow(10, -7))) {
                boolean isDuplicate = false;
                if (x >= minRange - 0.001 && x <= maxRange + 0.001) {
                    for (int j = 0; j < answers.size(); j++) {
                        if (Math.abs(x - (answers.get(j))) < Math.pow(10, -3)) {
                            isDuplicate = true;
                            break;
                        }
                    }
                    if (!(isDuplicate)) {
                        answers.add(x);
                    }
                }
            }
        }
        java.util.Collections.sort(answers);
        return answers;
    }

    public static void solveNewtonAST(Expression f, String format, double minRange, double maxRange, String varName) {
        ArrayList<Double> answers = findRoots(f, minRange, maxRange);
        if (answers.size() == 0) {
            System.out.println("This equation does not have any answers!!");
        } else if (answers.size() == 1) {
            double answer = answers.get(0);
            System.out.println("The answer : " + varName + " = " + AstUtils.format(answer));
        } else {
            System.out.println("Answer's : ");
            for (int i = 0; i < answers.size(); i++) {
                double answer = answers.get(i);
                if (i == (answers.size() - 1)) {
                    System.out.print(varName + (i + 1) + " = " + AstUtils.format(answer) + "\n");
                } else {
                    System.out.print(varName + (i + 1) + " = " + AstUtils.format(answer) + " , ");
                }
            }
        }
    }

    public static double calculateIntegral(Expression f, double a, double b) {
        if (a == b) {
            return 0.0;
        }
        int n = 10000;
        double h = (b - a) / n;
        double fa = f.evaluate(a);
        double fb = f.evaluate(b);
        if (!Double.isFinite(fa) || !Double.isFinite(fb)) {
            return Double.NaN;
        }
        double sum = fa + fb;
        for (int i = 1; i < n; i++) {
            double x = a + i * h;
            double y = f.evaluate(x);
            if (!Double.isFinite(y)) {
                return Double.NaN;
            }
            if (i % 2 != 0) {
                sum += 4.0 * y;
            } else {
                sum += 2.0 * y;
            }
        }
        return (sum * (h / 3.0));
    }

}