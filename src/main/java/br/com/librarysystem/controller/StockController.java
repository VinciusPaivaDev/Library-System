package br.com.librarysystem.controller;

import br.com.librarysystem.model.entities.Book;
import br.com.librarysystem.model.entities.User;
import br.com.librarysystem.model.enums.BookGenre;
import br.com.librarysystem.model.enums.BookStatus;
import br.com.librarysystem.model.enums.IndicativeRating;
import br.com.librarysystem.services.BookService;
import br.com.librarysystem.session.Session;
import br.com.librarysystem.ui.dialog.DialogConfirm;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.text.Normalizer;
import java.time.LocalDate;

public class StockController {

    
    @FXML
    private TextField addIsbnField;
    @FXML
    private Spinner<Integer> addQuantitySpinner;
    @FXML
    private TextField newIsbnField;
    @FXML
    private TextField titleField;
    @FXML
    private TextField authorField;
    @FXML
    private TextField publisherField;
    @FXML
    private DatePicker releaseDatePicker;
    @FXML
    private ComboBox ageRatingBox;
    @FXML
    private ComboBox genreBox;
    @FXML
    private ComboBox statusBox;
    @FXML
    private Spinner<Integer> newQuantitySpinner;
    @FXML
    private TextField removeIsbnField;
    @FXML
    private CheckBox removeConfirmCheck;

    private final BookService bookService;

    public StockController(BookService bookService) {
        this.bookService = bookService;
    }

    public void onAddCopies(ActionEvent actionEvent) {
        int values = addQuantitySpinner.getValue();
        Book book = bookService.findByIsbn(addIsbnField.getText());

        if (isValidIsbn()) {
            book.setQuantity(book.getQuantity() + values);
            bookService.updateDataBook(book);
        }
    }

    private boolean isValidIsbn() {
        return bookService.validIsbnCode(addIsbnField.getText());
    }

    // botão que cria o livro
    public void onCreateBook() {
        if (!isBlankBookFields()) {
            if (isCorrectBookData()) {
                bookService.registerBook(createBookFromFields());
            }
        }

    }

    private boolean isBlankBookFields() {
        if (newIsbnField.getText().isBlank()) {
            return true;
        }
        if (titleField.getText().isBlank()) {
            return true;
        }
        if (publisherField.getText().isBlank()) {
            return true;
        }
        if (releaseDatePicker.getValue() == null) {
            return true;
        }
        if (ageRatingBox.getPromptText().isBlank()) {
            return true;
        }
        if (genreBox.getPromptText().isBlank()) {
            return true;
        }
        if (statusBox.getPromptText().isBlank()) {
            return true;
        }
        if (newQuantitySpinner.getValue() == null) {
            return true;
        }

        return false;
    }

    private boolean isCorrectBookData() {
        if (!bookService.validIsbnCode(newIsbnField.getText())) {
            return false;
        }
        String titleNormalized = normalizeString(titleField.getText());
        if (titleNormalized.length() < 1 || titleNormalized.length() > 255) {
            return false;
        }
        String publisherNormalized = normalizeString(publisherField.getText());
        if (titleNormalized.length() < 1 || publisherNormalized.length() > 255) {
            return false;
        }
        if (releaseDatePicker.getValue().isAfter(LocalDate.now())) {
            return false;
        }
        // ComboBox ficaram de fora porque não tem muito o que olhar, já que usam dados fixos
        // estabeleci um limite de quantos livros podem ser adicionados de uma vez por enquanto
        if (newQuantitySpinner.getValue() <= 0 || newQuantitySpinner.getValue() >= 100) {
            return false;
        }

        return true;
    }
    // cria um livro a partir dos campos e depois retorna ele
    private Book createBookFromFields() {
        String bookIsbn = newIsbnField.getText();
        String bookTitle = titleField.getText();
        String bookAuthor = authorField.getText();
        String bookPublisher = publisherField.getText();
        LocalDate bookReleaseDate = releaseDatePicker.getValue();
        IndicativeRating bookRecommendAge = IndicativeRating.valueOf(ageRatingBox.getPromptText());
        BookGenre bookGenre = BookGenre.valueOf(genreBox.getPromptText());
        BookStatus bookStatus = BookStatus.valueOf(statusBox.getPromptText());
        Integer bookQuantity = newQuantitySpinner.getValue();

        return new Book(bookIsbn, bookTitle, bookAuthor, bookPublisher, bookReleaseDate,
                bookRecommendAge, bookGenre, bookStatus, bookQuantity);
    }

    private static String normalizeString(String originalWord) {
        String normalizedString = Normalizer.normalize(originalWord.trim(), Normalizer.Form.NFC);
        normalizedString = normalizedString.trim();
        normalizedString = normalizedString.replaceAll("\\s+", " ");

        return normalizedString;
    }

    public void onRemoveBook() {
        if (DialogConfirm.isConfirmed("Remover livro?", "Confirme se deseja remover o livro.")) {
            Book book = bookService.findByIsbn(removeIsbnField.getText());

            bookService.deleteBook(book);
        }
    }

    @FXML
    private void initialize() {
    }
}
