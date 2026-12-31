package br.com.librarysystem.ui.dialog;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class WarningWindow {

    @FXML
    private Label dialogTitleLabel;
    @FXML
    private Label dialogMessageLabel;

    private static Stage stage;

    public void onClose(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    public static void openWarningWindow(String title, String message) {
        FXMLLoader loader = new FXMLLoader(
                WarningWindow.class.getResource("/br/com/librarysystem/fxml/Dialog-Warning.fxml"));
        try {
            Parent parent = loader.load();
            WarningWindow controller = loader.getController();
            controller.setTitleAndMessage(title, message);

            stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(parent));
            stage.showAndWait();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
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
