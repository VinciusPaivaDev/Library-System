package br.com.librarysystem.ui.dialog;


import br.com.librarysystem.controller.MainController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

    /*
        ainda irei implementar certas coisas, como os titulos dos dialogos
        e as mensagens contendo os detalhes.
     */

public class DialogPassword {

    @FXML
    private Label dialogTitleLabel;
    @FXML
    private Label dialogMessageLabel;
    @FXML
    private VBox dialogDetailsBox;
    @FXML
    private Label dialogErrorLabel;
    @FXML
    private PasswordField passwordField;

    private static Stage stage;

    private static String password;

    public void onCancel() {
        stage.close();
    }

    public void onConfirm() {
        if (!passwordField.getText().isBlank()) {
            password = passwordField.getText();
        }
        stage.close();
    }

    public static String isPasswordProvided() {
        loadPasswordDialog();

        return password;
    }

    private static void loadPasswordDialog() {
        FXMLLoader loader = new FXMLLoader();
        URL url = MainController.class.getResource("../fxml/Dialog-Password.fxml");
        Parent parent;
        loader.setLocation(url);
        try {
            parent = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Scene scene = new Scene(parent);

        stage.setTitle("Password Dialog");
        stage.setScene(scene);
        stage.showAndWait();
    }

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
    }
}
