package procalculator.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import procalculator.service.CalculationResult;
import procalculator.service.CalculatorService;

public class CalculatorApp extends Application {
    @Override
    public void start(Stage stage) {

        Label titleLabel = new Label("ProCalculator");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField inputField = new TextField();
        inputField.setPromptText("e.g. x^2 - 4, sin(x), x^2 = 9");

        CheckBox degreeCheckBox = new CheckBox("Degree Mode (D)");

        TextField minField = new TextField("-10");
        minField.setPrefWidth(80);
        TextField maxField = new TextField("10");
        maxField.setPrefWidth(80);

        HBox minBox = new HBox(4, new Label("Min/a:"), minField);
        minBox.setAlignment(Pos.CENTER_LEFT);
        HBox maxBox = new HBox(4, new Label("Max/b:"), maxField);
        maxBox.setAlignment(Pos.CENTER_LEFT);

        Button simplifyBtn = new Button("Simplify");
        Button deriveBtn = new Button("Derive");
        Button solveBtn = new Button("Solve");
        Button indefIntBtn = new Button("Indefinite ∫");
        Button defIntBtn = new Button("Definite ∫");
        GraphPane graphPane = new GraphPane();

        Label resultLabel = new Label("Result will appear here...");
        resultLabel.setWrapText(true);
        resultLabel.setStyle("-fx-font-size: 14px;");

        simplifyBtn.setOnAction(e -> {
            try {
                CalculationResult res = CalculatorService.simplify(
                        inputField.getText(), degreeCheckBox.isSelected());
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");
                resultLabel.setText("Result: " + res.text);
                graphPane.setExpression(res.expression);
            } catch (Exception ex) {
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: red;");
                resultLabel.setText("Error: " + ex.getMessage());
            }
        });

        deriveBtn.setOnAction(e -> {
            try {
                CalculationResult res = CalculatorService.derive(
                        inputField.getText(), degreeCheckBox.isSelected());
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");
                resultLabel.setText("Result: " + res.text);
                graphPane.setExpression(res.expression);
            } catch (Exception ex) {
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: red;");
                resultLabel.setText("Error: " + ex.getMessage());
            }
        });

        indefIntBtn.setOnAction(e -> {
            try {
                CalculationResult res = CalculatorService.integrateIndefinite(
                        inputField.getText(), degreeCheckBox.isSelected());
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");
                resultLabel.setText("Result: " + res.text);
                graphPane.setExpression(res.expression);
            } catch (Exception ex) {
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: red;");
                resultLabel.setText("Error: " + ex.getMessage());
            }
        });

        defIntBtn.setOnAction(e -> {
            try {
                double a = Double.parseDouble(minField.getText().trim());
                double b = Double.parseDouble(maxField.getText().trim());
                CalculationResult res = CalculatorService.integrateDefinite(
                        inputField.getText(), a, b, degreeCheckBox.isSelected());
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");
                resultLabel.setText("Area [" + a + ", " + b + "]: " + res.text);
                graphPane.setExpression(res.expression);
                graphPane.setIntegralRange(a, b);
            } catch (NumberFormatException ex) {
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: red;");
                resultLabel.setText("Error: Min and Max must be valid numbers.");
            } catch (Exception ex) {
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: red;");
                resultLabel.setText("Error: " + ex.getMessage());
            }
        });

        solveBtn.setOnAction(e -> {
            try {
                double a = Double.parseDouble(minField.getText().trim());
                double b = Double.parseDouble(maxField.getText().trim());
                CalculationResult res = CalculatorService.solveEquation(inputField.getText(), a, b,
                        degreeCheckBox.isSelected());
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");
                resultLabel.setText(
                        res.roots == null ? "Result: " + res.text : "Roots [" + a + ", " + b + "]: " + res.text);
                graphPane.setExpression(res.expression);
                graphPane.setRoots(res.roots);
            } catch (NumberFormatException ex) {
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: red;");
                resultLabel.setText("Error: Min and Max must be valid numbers.");
            } catch (Exception ex) {
                resultLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: red;");
                resultLabel.setText("Error: " + ex.getMessage());
            }
        });

        FlowPane rangeRow = new FlowPane(8, 8, minBox, maxBox);
        FlowPane buttonsPane = new FlowPane(8, 8, simplifyBtn, solveBtn, deriveBtn, indefIntBtn, defIntBtn);

        VBox leftPanel = new VBox(12,
                titleLabel,
                new Label("Expression / Equation:"),
                inputField,
                degreeCheckBox,
                rangeRow,
                buttonsPane,
                new Label("Output:"),
                resultLabel);
        leftPanel.setPadding(new Insets(16));
        ScrollPane leftScroll = new ScrollPane(leftPanel);
        leftScroll.setFitToWidth(true);
        leftScroll.setMinWidth(210);
        leftScroll.setMaxWidth(380);

        BorderPane root = new BorderPane();
        leftScroll.prefWidthProperty().bind(root.widthProperty().multiply(0.32));
        root.setLeft(leftScroll);
        root.setCenter(graphPane);
        graphPane.setMinSize(0, 0);

        Scene scene = new Scene(root, 1000, 650);
        stage.setTitle("ProCalculator 2.0");
        stage.setScene(scene);
        stage.setMinWidth(550);
        stage.setMinHeight(420);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
