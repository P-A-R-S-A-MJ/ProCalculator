package procalculator.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.Cursor;
import procalculator.ast.AstUtils;
import javafx.scene.text.Font;
import procalculator.ast.Expression;

public class GraphPane extends Pane {
    private final Canvas canvas = new Canvas();
    private Expression currentExpression = null;

    private double centerX = 0.0;
    private double centerY = 0.0;
    private double scale = 50.0;
    private double lastMousX;
    private double lastMouseY;

    public GraphPane() {
        canvas.setManaged(false);
        getChildren().add(canvas);
        setOnMousePressed(e -> {
            lastMousX = e.getX();
            lastMouseY = e.getY();
            setCursor(Cursor.CLOSED_HAND);
        });
        setOnMouseDragged(e -> {
            centerX -= (e.getX() - lastMousX) / scale;
            centerY += (e.getY() - lastMouseY) / scale;
            lastMousX = e.getX();
            lastMouseY = e.getY();
            draw();
        });
        setOnMouseReleased(event -> setCursor(Cursor.DEFAULT));

        setOnScroll(e -> {
            if (e.getDeltaY() == 0) {
                return;
            }
            double beforeX = toMathX(e.getX());
            double beforeY = toMathY(e.getY());
            double factor;
            if (e.getDeltaY() > 0) {
                factor = 1.15;
            } else {
                factor = 1.0 / 1.15;
            }
            double newScale = scale * factor;
            if (newScale < 1e-5 || newScale > 1e6) {
                return;
            } else {
                scale = newScale;
            }
            double afterX = toMathX(e.getX());
            double afterY = toMathY(e.getY());
            centerX += (beforeX - afterX);
            centerY += (beforeY - afterY);
            draw();
        });
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        draw();
    }

    public void setExpression(Expression expr) {
        this.currentExpression = expr;
        draw();
    }

    private double toScreenX(double mathX) {
        return canvas.getWidth() / 2.0 + (mathX - centerX) * scale;
    }

    private double toScreenY(double mathY) {
        return canvas.getHeight() / 2.0 - (mathY - centerY) * scale;
    }

    private double toMathX(double screenX) {
        return centerX + (screenX - canvas.getWidth() / 2.0) / scale;
    }

    private double toMathY(double screenY) {
        return centerY - (screenY - canvas.getHeight() / 2.0) / scale;
    }

    public void draw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, w, h);

        drawGridAndAxes(gc, w, h);
        drawExpression(gc, w, h);
    }

    private double calculateGridStep() {
        double rawStep = 80.0 / scale;
        double magnitude = Math.pow(10, Math.floor(Math.log10(rawStep)));
        double normalized = rawStep / magnitude;
        if (normalized < 1.5) {
            return 1 * magnitude;
        } else if (normalized < 3.5) {
            return 2 * magnitude;
        } else if (normalized < 7.5) {
            return 5 * magnitude;
        } else {
            return 10 * magnitude;
        }
    }

    private void drawGridAndAxes(GraphicsContext gc, double w, double h) {
        double minX = toMathX(0);
        double maxX = toMathX(w);
        double minY = toMathY(h);
        double maxY = toMathY(0);
        double step = calculateGridStep();
        long startX = (long) Math.floor(minX / step);
        long endX = (long) Math.ceil(maxX / step);
        long startY = (long) Math.floor(minY / step);
        long endY = (long) Math.ceil(maxY / step);

        gc.setStroke(Color.web("#e5e7eb"));
        gc.setLineWidth(1.0);

        for (long i = startX; i <= endX; i++) {
            double x = i * step;
            double px = toScreenX(x);
            gc.strokeLine(px, 0, px, h);
        }
        for (long i = startY; i <= endY; i++) {
            double y = i * step;
            double py = toScreenY(y);
            gc.strokeLine(0, py, w, py);
        }

        double originX = toScreenX(0);
        double originY = toScreenY(0);

        double xLabelY = Math.max(15, Math.min(h - 8, originY + 14));
        double yLabelX = Math.max(5, Math.min(w - 45, originX + 5));

        gc.setStroke(Color.web("#333333"));
        gc.setLineWidth(2.0);
        gc.strokeLine(0, originY, w, originY);
        gc.strokeLine(originX, 0, originX, h);

        gc.setFill(Color.web("#555555"));
        gc.setFont(Font.font(11));

        for (long i = startX; i <= maxX; i++) {
            double x = i * step;
            if (i == 0)
                continue;
            double px = toScreenX(x);
            gc.fillText(AstUtils.format(x), px + 3, xLabelY);
        }
        for (long i = startY; i <= endY; i++) {
            double y = i * step;
            if (i == 0)
                continue;
            double py = toScreenY(y);
            gc.fillText(AstUtils.format(y), yLabelX, py - 3);
        }
    }

    private void drawExpression(GraphicsContext gc, double w, double h) {
        if (currentExpression == null) {
            return;
        }

        gc.setStroke(Color.web("#2563eb"));
        gc.setLineWidth(2.5);
        gc.beginPath();

        boolean isDrawing = false;
        double prevPy = 0;

        for (int px = 0; px <= w; px++) {
            double mathX = toMathX(px);
            double mathY = currentExpression.evaluate(mathX);

            if (!Double.isFinite(mathY)) {
                isDrawing = false;
                continue;
            }

            double py = toScreenY(mathY);

            if (py < -h * 2 || py > h * 3) {
                isDrawing = false;
                continue;
            }

            if (isDrawing && Math.abs(py - prevPy) > h) {
                isDrawing = false;
            }

            if (!isDrawing) {
                gc.moveTo(px, py);
                isDrawing = true;
            } else {
                gc.lineTo(px, py);
            }
            prevPy = py;
        }

        gc.stroke();
    }
}
