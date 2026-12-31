package br.com.librarysystem.ui.dialog;

import br.com.librarysystem.controller.MainController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class DialogConfirm {

    @FXML
    private StackPane root;
    @FXML
    private Label dialogTitleLabel;
    @FXML
    private Label dialogMessageLabel;
    @FXML
    private VBox dialogDetailsBox;

    private static Stage stage;

    private static boolean choice;
    // melhorar para ter mensagens personalizadas
    public void onCancel() {
        choice = false;
        stage.close();
    }

    public void onConfirm() {
        choice = true;
        stage.close();
    }

    public static boolean isConfirmed(String title, String message) {
        confirmationDialog(title, message);

        return choice;
    }

    private static void confirmationDialog(String title, String message) {
        FXMLLoader loader = new FXMLLoader();
        URL url = MainController.class.getResource("../fxml/Dialog-Confirm.fxml");
        Parent parent;
        loader.setLocation(url);
        try {
            parent = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        DialogConfirm controller = loader.getController();
        controller.setTitleAndMessage(title, message);

        Scene scene = new Scene(parent);

        stage = new Stage();
        stage.setTitle("Confirm Dialog");
        stage.setScene(scene);
        choice = false;
        stage.showAndWait();
    }

    private void setTitleAndMessage(String title, String message) {
        dialogTitleLabel.setText(title);
        dialogMessageLabel.setText(message);
    }

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
    }
}
