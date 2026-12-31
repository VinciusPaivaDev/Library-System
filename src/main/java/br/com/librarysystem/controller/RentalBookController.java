package br.com.librarysystem.controller;

import br.com.librarysystem.main.Run;
import br.com.librarysystem.ui.dialog.DialogConfirm;
import br.com.librarysystem.session.Session;
import br.com.librarysystem.ui.dialog.WarningWindow;
import br.com.librarysystem.model.entities.User;
import br.com.librarysystem.services.BookService;
import br.com.librarysystem.services.RentService;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class RentalBookController {

    @FXML
    private Label rentalMessageLabel;
    @FXML
    private DatePicker dueDatePicker;
    @FXML
    private Spinner<Integer> rentalQuantitySpinner;
    @FXML
    private VBox rentalIsbnBox;
    @FXML
    private TextField firstTextField;

    private final RentService rentService;
    private final BookService bookService;

    private User loggedUser;

    private List<TextField> textFields = new ArrayList<>();
    private List<String> isbnCodes = new ArrayList<>();

    public RentalBookController(RentService rentService, BookService bookService) {
        this.rentService = rentService;
        this.bookService = bookService;
    }

    public void onConfirmRental() {
        if (validRentalDate()) {
            WarningWindow.openWarningWindow("Data de aluguel", "A data do aluguel não é um dia válido!");
            throw new RuntimeException("Data de aluguel inválida!");
        }
        if (validIsbnCodes()) {
            WarningWindow.openWarningWindow("Código inválido", "O Código ISBN informado é inválido!");
            throw new RuntimeException("Código ISBN inválido!");
        }

        if (DialogConfirm.isConfirmed("Confirmar aluguel.", "Deseja confirmar o aluguel desses livros?")) {
            List<Long> booksId = mountBookIdsList();
            rentService.rentBooks(loggedUser, dueDatePicker.getValue(), booksId);

            Run.loadMainScene();

        }

    }

    private boolean validIsbnCodes() {
        for (String isbn: isbnCodes) {
            if (!bookService.validIsbnCode(isbn)) {
                return false;
            }
        }

        return true;
    }

    private boolean validRentalDate() {
        LocalDate returnDate = dueDatePicker.getValue();
        if (dueDatePicker.getValue() == null) {
            return false;
        }
        if (returnDate.isAfter(LocalDate.now())) {
            return false;
        }
        return true;
    }

    private List<Long> mountBookIdsList() {
        isbnCodes.clear();
        for (TextField field: textFields) {
            if (!field.getText().isBlank()) {
                isbnCodes.add(field.getText());
            }
        }

        List<Long> booksId = new ArrayList<>();
        for (String isbn: isbnCodes) {
            long bookId = bookService.findByIsbn(isbn).getBookId();
            booksId.add(bookId);
        }

        return booksId;
    }
    // esse metodo remove a ultima isbnBox da UI
    private void removeIsbnBox() {
        rentalIsbnBox.getChildren().removeLast();
        textFields.removeLast();
    }
    // esse metodo adiciona mais isbnBox na UI
    private void addIsbnBox(Integer value) {
        Label bookLabel = new Label("Livro " + value);
        bookLabel.getStyleClass().add("form-label");
        TextField bookTextField = new TextField();
        bookTextField.setPromptText("Digite o código ISBN");
        bookTextField.getStyleClass().add("form-field");

        textFields.add(bookTextField);
        rentalIsbnBox.getChildren().add(new VBox(bookLabel, bookTextField));
    }

    @FXML
    public void initialize() {
        loggedUser = Session.getSessionUser();
        // adiciona um ouvinte que vai ouvir as mudanças no spinner
        rentalQuantitySpinner.valueProperty().addListener(new ChangeListener<Integer>() {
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
