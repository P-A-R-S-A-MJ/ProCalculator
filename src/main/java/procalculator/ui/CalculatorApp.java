package procalculator.ui;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
public class CalculatorApp extends Application {
    @Override
    public void start(Stage stage) {
        Label titleLabel = new Label("ProCalculator 2.0 - JavaFX Ready!");
        StackPane root = new StackPane(titleLabel);
        Scene scene = new Scene(root, 900, 600);

        stage.setTitle("ProCalculator");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}

