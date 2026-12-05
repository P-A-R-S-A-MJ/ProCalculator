package procalculator.service;

import java.util.ArrayList;
import java.util.Collections;
import procalculator.ast.AstUtils;
import procalculator.ast.Expression;
import procalculator.ast.operator.Subtraction;
import procalculator.engine.NumericalEngine;
import procalculator.parser.ExpressionParser;
import procalculator.parser.Tokenizer;

public class CalculatorService {

    private static class PreparedInput {
        final ArrayList<String> tokens;
        final String mainVar;

        private PreparedInput(ArrayList<String> tokens, String mainVar) {
            this.tokens = tokens;
            this.mainVar = mainVar;
        }
    }

    private static PreparedInput prepare(String input, boolean isDegreeMode) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter an expression.");
        }
        AstUtils.isDegreeMode = isDegreeMode;
        ArrayList<String> tokens = Tokenizer.tokenize(input);
        String mainVar = "";
        boolean isMulti = false;
        for (int i = 0; i < tokens.size(); i++) {
            String word = tokens.get(i);
            if (word.length() == 1 && word.matches("[a-zA-Z]")) {
                if (word.equalsIgnoreCase("d") || word.equalsIgnoreCase("e")) {
                    continue;
                }
                if (mainVar.equals("")) {
                    mainVar = word;
                } else if (!(mainVar.equals(word))) {
                    isMulti = true;
                    break;
                }

            }
        }
        if (isMulti) {
            throw new IllegalArgumentException("Multi-variable expressions are not supported yet.");
        }
        if (!mainVar.isEmpty() && !mainVar.equals("x")) {
            Collections.replaceAll(tokens, mainVar, "x");
        }
        Tokenizer.handleImplicitMultiplication(tokens);
        int parenBalance = 0;
        for (String token : tokens) {
            if (token.equals("(")) {
                parenBalance++;
            } else if (token.equals(")")) {
                parenBalance--;
            }
            if (parenBalance < 0) {
                throw new IllegalArgumentException("Unbalanced parentheses.");
            }
        }
        if (parenBalance != 0) {
            throw new IllegalArgumentException("Unbalanced parentheses.");
        }
        return new PreparedInput(tokens, mainVar);
    }

    private static String restoreVar(String result, String mainVar) {
        if (!mainVar.isEmpty() && !mainVar.equals("x")) {
            return result.replace("x", mainVar);
        } else {
            return result;
        }
    }

    public static CalculationResult simplify(String input, boolean isDegreeMode) {
        PreparedInput prep = prepare(input, isDegreeMode);
        Expression simplified = ExpressionParser.parse(prep.tokens).Simplify();
        String text = restoreVar(simplified.print(), prep.mainVar);
        return new CalculationResult(text, simplified);
    }

    public static CalculationResult derive(String input, boolean isDegreeMode) {
        PreparedInput prep = prepare(input, isDegreeMode);
        Expression mathTree = ExpressionParser.parse(prep.tokens);
        Expression derivative = mathTree.derive().Simplify();
        String text = restoreVar(derivative.print(), prep.mainVar);
        return new CalculationResult(text, derivative);
    }

    public static CalculationResult integrateIndefinite(String input, boolean isDegreeMode) {
        PreparedInput prep = prepare(input, isDegreeMode);
        Expression mathTree = ExpressionParser.parse(prep.tokens);
        Expression integralTree = mathTree.Simplify().integrate();
        if (integralTree == null) {
            throw new UnsupportedOperationException("This integral is not supported symbolically yet.");
        } else {
            integralTree = integralTree.Simplify();
            String text = restoreVar(integralTree.print(), prep.mainVar) + " + C";
            return new CalculationResult(text, integralTree);
        }
    }

    public static CalculationResult integrateDefinite(String input, double a, double b, boolean isDegreeMode) {
        PreparedInput prep = prepare(input, isDegreeMode);
        Expression mathTree = ExpressionParser.parse(prep.tokens);
        double area = NumericalEngine.calculateIntegral(mathTree, a, b);
        if (Double.isNaN(area)) {
            throw new ArithmeticException("Integral is undefined or divergent on this interval.");
        }
        String text = AstUtils.format(area);
        return new CalculationResult(text, mathTree, null, area);
    }

    public static CalculationResult solveEquation(String input, double minRange, double maxRange,
            boolean isDegreeMode) {
        if (minRange >= maxRange) {
            throw new IllegalArgumentException("Min range must be less than max range.");
        }
        PreparedInput prep = prepare(input, isDegreeMode);
        Expression equationTree;
        if (prep.tokens.contains("=")) {
            int equalIndex = prep.tokens.indexOf("=");
            if (equalIndex != prep.tokens.lastIndexOf("=") || equalIndex == 0 || equalIndex == prep.tokens.size() - 1) {
                throw new IllegalArgumentException("Invalid equation.");
            }
            ArrayList<String> leftList = new ArrayList<>(prep.tokens.subList(0, equalIndex));
            ArrayList<String> rightList = new ArrayList<>(prep.tokens.subList((equalIndex + 1), prep.tokens.size()));
            Expression leftTree = ExpressionParser.parse(leftList);
            Expression rightTree = ExpressionParser.parse(rightList);
            if (!prep.tokens.contains("x")) {
                Expression simpLeft = leftTree.Simplify();
                Expression simpRight = rightTree.Simplify();
                double leftAnswer = simpLeft.evaluate(0);
                double rightAnswer = simpRight.evaluate(0);
                if (simpLeft.equals(simpRight) || Math.abs(leftAnswer - rightAnswer) < 1e-9) {
                    return new CalculationResult("True", null);
                } else {
                    return new CalculationResult("False", null);
                }
            } else {
                equationTree = new Subtraction(leftTree, rightTree);
            }
        } else {
            equationTree = ExpressionParser.parse(prep.tokens);
        }
        ArrayList<Double> roots = NumericalEngine.findRoots(equationTree, minRange, maxRange);
        String printVar = prep.mainVar.isEmpty() ? "x" : prep.mainVar;
        String text;
        if (roots.isEmpty()) {
            text = "No roots found in [" + AstUtils.format(minRange) + ", " + AstUtils.format(maxRange) + "]";
        } else if (roots.size() == 1) {
            text = printVar + " = " + AstUtils.format(roots.get(0));
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < roots.size(); i++) {
                sb.append(printVar + (i + 1) + " = " + AstUtils.format(roots.get(i)));
                if (i < (roots.size() - 1)) {
                    sb.append(" , ");
                }
            }
            text = sb.toString();
        }
        return new CalculationResult(text, equationTree, roots, null);
    }
}
