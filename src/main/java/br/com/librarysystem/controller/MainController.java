package br.com.librarysystem.controller;

import br.com.librarysystem.main.Run;
import br.com.librarysystem.session.Session;
import br.com.librarysystem.model.entities.Book;
import br.com.librarysystem.model.entities.RentOrder;
import br.com.librarysystem.model.enums.RentalStatus;
import br.com.librarysystem.services.BookService;
import br.com.librarysystem.services.RentService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

public class MainController {


    @FXML
    private BorderPane root;
    @FXML
    private VBox mainPage;
    @FXML
    private TextField searchField;
    @FXML
    private HBox rentedShelf;
    @FXML
    private HBox returnedShelf;
    @FXML
    private VBox rentalPage;
    @FXML
    private VBox returnPage;
    @FXML
    private VBox stockPage;
    @FXML
    private VBox toolsPage;
    @FXML
    private VBox settingsPage;

    private BookService bookService;
    private RentService rentService;

    public MainController(BookService bookService, RentService rentService) {
        this.bookService = bookService;
        this.rentService = rentService;
    }

    public void onShowMainPage(ActionEvent actionEvent) {
        show(mainPage, true);
        show(rentalPage, false);
        show(returnPage, false);
        show(stockPage, false);
        show(toolsPage, false);
        show(settingsPage, false);
    }

    public void onRentalPage(ActionEvent actionEvent) {
        show(mainPage, false);
        show(rentalPage, true);
        show(returnPage, false);
        show(stockPage, false);
        show(toolsPage, false);
        show(settingsPage, false);
    }

    public void onReturnPage(ActionEvent actionEvent) {
        show(mainPage, false);
        show(rentalPage, false);
        show(returnPage, true); // pagina de devolução
        show(stockPage, false);
        show(toolsPage, false);
        show(settingsPage, false);
    }

    public void onStockPage(ActionEvent actionEvent) {
        show(mainPage, false);
        show(rentalPage, false);
        show(returnPage, false);
        show(stockPage, true); // stock
        show(toolsPage, false);
        show(settingsPage, false);
    }

    public void onToolsPage(ActionEvent actionEvent) {
        show(mainPage, false);
        show(rentalPage, false);
        show(returnPage, false);
        show(stockPage, false);
        show(toolsPage, true); // tools page
        show(settingsPage, false);
    }

    public void onShowSettings(ActionEvent actionEvent) {
        show(mainPage, false);
        show(rentalPage, false);
        show(returnPage, false);
        show(stockPage, false);
        show(toolsPage, false);
        show(settingsPage, true);
    }

    public void onShowAccount(ActionEvent actionEvent) {
        show(mainPage, false);
        show(rentalPage, false);
        show(settingsPage, true);
    }
    // metodo para modificar a visibilidade e manuseio
    private void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    public void onSearch(ActionEvent actionEvent) {
        try {
            Session.setInitialWord(searchField.getText());
            Run.loadSearchScene();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao carregar a pagina" + e);
        }
    }

    public void onClearSearch() {
        searchField.clear();
    }

    private void mountShelf(List<Book> bookList, HBox shelf) {
        shelf.getChildren().clear();
        shelf.setVisible(true);

        for (Book book: bookList) {
            Label labelTitle = new Label(book.getTitle());
            labelTitle.getStyleClass().add("book-title");
            StackPane card = new StackPane(labelTitle);
            card.getStyleClass().addAll("book", "cover-1");

            shelf.getChildren().add(card);
        }
    }

    @FXML
    public void initialize() {
        List<RentOrder> rents = rentService.findRent(Session.getSessionUser().getId());
        List<Book> rentedBooks = new ArrayList<>();
        List<Book> returnedBooks = new ArrayList<>();
        for (RentOrder r: rents) {
            if (r.getRentalStatus().equals(RentalStatus.OPEN)) {
                rentedBooks.add(bookService.findById(r.getBookID()));
            }
            if (r.getRentalStatus().equals(RentalStatus.COMPLETED)) {
                returnedBooks.add(bookService.findById(r.getBookID()));
            }
        }
        // chamam o metodo que monta as prateleiras
        mountShelf(rentedBooks, rentedShelf);
        mountShelf(returnedBooks, returnedShelf);
    }

}
