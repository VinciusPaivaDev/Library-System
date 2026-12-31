package br.com.librarysystem.controller;

import br.com.librarysystem.main.Run;
import br.com.librarysystem.ui.dialog.DialogConfirm;
import br.com.librarysystem.session.Session;
import br.com.librarysystem.model.entities.User;
import br.com.librarysystem.services.RentService;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class ReturnBookController {

    // 9786500000023 Fundamentos de Redes Modernas
    // 9786500000047 Arquitetura de Sistemas na Prática
    // 9786500000061 Segurança Cibernética Desmistificada

    @FXML
    private Spinner<Integer> returnQuantitySpinner;
    @FXML
    private VBox returnIsbnBox;
    @FXML
    private TextField firstTextField;

    private final RentService rentService;

    private User loggedUser;

    private List<TextField> textFields = new ArrayList<>();
    private List<String> isbnCodes = new ArrayList<>();

    public ReturnBookController(RentService rentService) {
        this.rentService = rentService;
    }
    // melhorar retorno de livros no futuro
    public void onConfirmReturn() {
        isbnCodes.clear();

        String message = "Confirme se realmente deseja devolver os livros";
        if (DialogConfirm.isConfirmed("Confirmar ação.", message)) {
            mountReturnIsbnList();

            for (String isbn: isbnCodes) {
                rentService.returnBook(loggedUser.getId(), isbn);
            }

            Run.loadMainScene();
        }
    }
    // deixa preparado uma lista com os código isbn
    private void mountReturnIsbnList() {
        isbnCodes.clear();
        for (TextField t: textFields) {
            if (!t.getText().isBlank()) {
                isbnCodes.add(t.getText());
            }
        }
    }

    private void removeIsbnBox() {
        returnIsbnBox.getChildren().removeLast();
        textFields.removeLast();
    }

    private void addIsbnBox(Integer value) {
        Label bookLabel = new Label("Livro " + value);
        bookLabel.getStyleClass().add("form-label");
        TextField bookTextField = new TextField();
        bookTextField.setPromptText("Digite o código ISBN");
        bookTextField.getStyleClass().add("form-field");

        textFields.add(bookTextField);
        returnIsbnBox.getChildren().add(new VBox(bookLabel, bookTextField));
    }

    @FXML
    public void initialize() {
        loggedUser = Session.getSessionUser();
        returnQuantitySpinner.valueProperty().addListener(new ChangeListener<>() {
            @Override
            public void changed(ObservableValue<? extends Integer> observable, Integer oldValue, Integer newValue) {
                if (newValue > oldValue) {
                    addIsbnBox(newValue);
                } else {
                    removeIsbnBox();
                }
            }
        });

        textFields.add(firstTextField);
    }
}
