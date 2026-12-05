package procalculator.service;

import java.util.ArrayList;
import procalculator.ast.Expression;

public class CalculationResult {
    public final String text;
    public final Expression expression;
    public final ArrayList<Double> roots;
    public final Double numericValue;

    public CalculationResult(String text, Expression expression, ArrayList<Double> roots, Double numericValue) {
        this.text = text;
        this.expression = expression;
        this.roots = roots;
        this.numericValue = numericValue;
    }

    public CalculationResult(String text, Expression expression) {
        this(text, expression, null, null);
    }
}
