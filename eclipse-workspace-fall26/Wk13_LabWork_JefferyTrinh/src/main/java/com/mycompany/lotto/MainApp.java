package com.mycompany.lotto;

import java.util.Hashtable;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

@SuppressWarnings("deprecation")
public class MainApp extends Application
{
    private LottoService service = new LottoService();

    private Hashtable<Integer,String> runResults = new Hashtable<>();

    private int runCount = 0;

    @Override
    public void start(Stage stage)
    {
        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);

        Label lblMin = new Label("Minimum Number");

        TextField txtMin = new TextField();

        Label lblMax = new Label("Maximum Number");

        TextField txtMax = new TextField();

        Label lblQuantity = new Label("Quantity of Balls");

        TextField txtQuantity = new TextField();

        Button btnGenerate = new Button("Generate Lotto Numbers");

        Label lblLatest = new Label("Latest Result");

        TextArea txtLatest = new TextArea();

        txtLatest.setEditable(false);

        Label lblHistory = new Label("Run History");

        TextArea txtHistory = new TextArea();

        txtHistory.setEditable(false);

        Label lblStatus = new Label("Ready");

        grid.add(lblMin,0,0);
        grid.add(txtMin,1,0);

        grid.add(lblMax,0,1);
        grid.add(txtMax,1,1);

        grid.add(lblQuantity,0,2);
        grid.add(txtQuantity,1,2);

        grid.add(btnGenerate,1,3);

        grid.add(lblLatest,0,4);
        grid.add(txtLatest,1,4);

        grid.add(lblHistory,0,5);
        grid.add(txtHistory,1,5);

        grid.add(lblStatus,1,6);

        btnGenerate.setOnAction(e ->
        {
            try
            {
                if(runCount >= 5)
                {
                    lblStatus.setText("Maximum 5 runs reached.");

                    return;
                }

                int min = Integer.parseInt(txtMin.getText());

                int max = Integer.parseInt(txtMax.getText());

                int quantity = Integer.parseInt(txtQuantity.getText());

                if(min < 0 || min > 100)
                {
                    lblStatus.setText("Minimum must be 0-100.");
                    return;
                }

                if(max < 0 || max > 100)
                {
                    lblStatus.setText("Maximum must be 0-100.");
                    return;
                }

                if(min > max)
                {
                    lblStatus.setText("Minimum cannot exceed maximum.");
                    return;
                }

                if(quantity <= 0)
                {
                    lblStatus.setText("Quantity must be positive.");
                    return;
                }

                int availableNumbers = (max - min + 1);

                if(quantity > availableNumbers)
                {
                    lblStatus.setText("Quantity exceeds available values.");

                    return;
                }

                lblStatus.setText("Generating...");

                Thread thread =
                        new Thread(() ->
                {
                    try
                    {
                        String result =
                            service.generateNumbers(
                                    min,
                                    max,
                                    quantity);

                        service.saveResult(
                                min,
                                max,
                                quantity,
                                result);

                        runCount++;

                        runResults.put(
                                runCount,
                                result);

                        Platform.runLater(() ->
                        {
                            txtLatest.setText(
                                    result);

                            StringBuilder history =
                                    new StringBuilder();

                            for(Integer key :
                                    runResults.keySet())
                            {
                                history.append("Run ")
                                       .append(key)
                                       .append(": ")
                                       .append(
                                          runResults.get(key))
                                       .append("\n");
                            }

                            txtHistory.setText(history.toString());

                            lblStatus.setText("Run saved successfully.");
                        });
                    }
                    catch(Exception ex)
                    {
                        Platform.runLater(() ->
                        {
                            lblStatus.setText(ex.getMessage());
                        });
                    }
                });

                thread.start();
            }
            catch(NumberFormatException ex)
            {
                lblStatus.setText("Enter numeric values only.");
            }
        });

        Scene scene = new Scene(grid, 700, 500);

        stage.setScene(scene);

        stage.setTitle("JavaFX Lotto Generator");

        stage.show();
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}