package org.katyshevtseva.fictionfusion;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Label label = new Label("FictionFusion");
        Button button = new Button("Нажми меня");

        button.setOnAction(event -> label.setText("Кнопка нажата!"));

        VBox root = new VBox(15, label, button);
        root.setAlignment(Pos.CENTER);

        stage.setTitle("FictionFusion");
        stage.setScene(new Scene(root, 400, 250));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
