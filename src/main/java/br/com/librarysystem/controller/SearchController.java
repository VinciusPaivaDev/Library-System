package br.com.librarysystem.controller;

import br.com.librarysystem.main.Run;
import br.com.librarysystem.model.entities.Book;
import br.com.librarysystem.services.BookService;
import br.com.librarysystem.session.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;

import java.util.List;

public class SearchController {

    @FXML
    private VBox searchPage;
    @FXML
    private TextField searchField;
    @FXML
    private Label resultsTitleLabel;
    @FXML
    private Label resultsCountLabel;
    @FXML
    private Label emptyResultsLabel;
    @FXML
    private ScrollPane booksScroll;
    @FXML
    private VBox shelfRoot;
    @FXML
    private FlowPane booksContainer;
    @FXML
    private Region bookShelf;

    private String initialWorld;

    private BookService bookService;

    public SearchController(BookService bookService) {
        this.bookService = bookService;
        this.initialWorld = Session.getInitialWord();
    }

    public void backToMainPage() {
        Run.loadMainScene();
    }

    public void searchBook() {
        List<Book> booksFound = bookService.betterSearch(searchField.getText());

        resultsTitleLabel.setText("Resultados da busca por: " + searchField.getText());
        resultsCountLabel.setText(booksFound.size() + " livros");

        if (booksFound.isEmpty()) {
            emptyResultsLabel.setVisible(true);
            emptyResultsLabel.setManaged(true);
        } else {
            emptyResultsLabel.setVisible(false);
            emptyResultsLabel.setManaged(false);
        }

        mountBooks(booksFound);
    }

    public void clearSearch() {
        searchField.clear();
    }

    private void mountBooks(List<Book> books) {
        booksContainer.getChildren().clear();
        for (Book b: books) {
            StackPane book = mountBookStackPane(new Label(b.getTitle()));

            // fazer a logica de adicionar um bookContainer novo + prateleira a cada livro

            booksContainer.getChildren().add(book);
        }

    }
    // metodo que monta um stackpane formatado e estilizado para livros
    private StackPane mountBookStackPane(Label labelTitle) {
        labelTitle.getStyleClass().add("book-title");
        StackPane book = new StackPane(labelTitle);
        book.getStyleClass().addAll("book", "cover-2");

        return book;
    }

    @FXML
    public void initialize() {
        searchField.setText(initialWorld);
        searchBook();
    }

}
