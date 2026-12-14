
package application;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Hashtable;
import java.util.Enumeration;

public class Main extends Application {

    private int runCount = 0;
    private static final int MAX_RUNS = 5;

    @Override
    public void start(Stage primaryStage) {

        Label title = new Label("Quick Pick Lotto");

        title.setStyle(
                "-fx-font-size: 24px;"
                + "-fx-font-weight: bold;");

        // Create input spinners
        Spinner<Integer> minSpinner =
                new Spinner<>(0, 100, 1);

        Spinner<Integer> maxSpinner =
                new Spinner<>(0, 100, 42);

        Spinner<Integer> quantitySpinner =
                new Spinner<>(1, 101, 6);

        // Create GridPane
        GridPane grid = new GridPane();

        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));
        grid.setAlignment(Pos.CENTER);

        grid.add(new Label("Minimum number:"), 0, 0);
        grid.add(minSpinner, 1, 0);

        grid.add(new Label("Maximum number:"), 0, 1);
        grid.add(maxSpinner, 1, 1);

        grid.add(new Label("Quantity of balls:"), 0, 2);
        grid.add(quantitySpinner, 1, 2);

        grid.setStyle(
                "-fx-border-color: gray;"
                + "-fx-border-radius: 5;");

        // Create button and labels
        Button generateButton =
                new Button("Generate Lotto Numbers");

        Label runLabel = new Label("Runs: 0 / 5");

        Label resultTitle =
                new Label("Your lotto numbers are:");

        Label resultLabel = new Label("");

        resultLabel.setWrapText(true);

        resultLabel.setStyle(
                "-fx-font-size: 18px;"
                + "-fx-font-weight: bold;");

        // Button event
        generateButton.setOnAction(event -> {

            int min = minSpinner.getValue();
            int max = maxSpinner.getValue();
            int quantity = quantitySpinner.getValue();

            // Input validation
            if (min > max) {

                resultLabel.setText(
                        "Minimum cannot exceed maximum.");
                return;
            }

            if (quantity > max - min + 1) {

                resultLabel.setText(
                        "Not enough unique numbers.");
                return;
            }

            if (runCount >= MAX_RUNS) {

                resultLabel.setText(
                        "Maximum 5 runs reached.");
                return;
            }

            int currentRun = runCount + 1;

            generateButton.setDisable(true);

            // Create background thread
            Thread lottoThread = new Thread(() -> {

                try {

                    // Generate unique numbers
                    String numbers =
                            LottoGenerator.generateNumbers(
                                    min, max, quantity);

                    // Save results to database
                    DBConnection.saveResult(
                            currentRun, min, max,
                            quantity, numbers);

                    // Retrieve database records
                    try {

                        Hashtable<Integer, String> history =
                                DBConnection.loadResults();

                        Enumeration<Integer> keys =
                                history.keys();

                        while (keys.hasMoreElements()) {

                            int key = keys.nextElement();

                            System.out.println(
                                    "ID: " + key
                                    + " Numbers: "
                                    + history.get(key));
                        }

                    } catch (Exception ex) {

                        ex.printStackTrace();
                    }

                    // Update JavaFX interface
                    Platform.runLater(() -> {

                        runCount = currentRun;

                        resultLabel.setText(numbers);

                        runLabel.setText(
                                "Runs: " + runCount + " / 5");

                        generateButton.setDisable(
                                runCount >= MAX_RUNS);
                    });

                } catch (Exception e) {

                    e.printStackTrace();

                    Platform.runLater(() -> {

                        resultLabel.setText(
                                "Error: " + e.getMessage());

                        generateButton.setDisable(false);
                    });
                }

            });

            lottoThread.start();
        });

        // Create main layout
        VBox root = new VBox(
                15, title, grid, generateButton,
                runLabel, resultTitle, resultLabel);

        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 550, 420);

        primaryStage.setTitle("Quick Pick Lotto");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {

        launch(args);
    }
}
