package br.com.librarysystem.ui.startup;

import javafx.application.Preloader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class ProgressBar extends Preloader {

    private Stage stage;
    private javafx.scene.control.ProgressBar bar;

    private Scene createPreloaderScene() {
        bar = new javafx.scene.control.ProgressBar();
        BorderPane borderPane = new BorderPane();
        borderPane.setCenter(bar);
        return new Scene(borderPane, 600, 400);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.stage = stage;
        stage.setScene(createPreloaderScene());
        stage.show();
    }


}
