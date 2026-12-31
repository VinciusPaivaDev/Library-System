package br.com.librarysystem.main;

import br.com.librarysystem.context.AppContext;
import br.com.librarysystem.controller.*;
import br.com.librarysystem.dao.BookDao;
import br.com.librarysystem.dao.RentOrderDao;
import br.com.librarysystem.dao.UserDao;
import br.com.librarysystem.dao.impl.BookDaoImpl;
import br.com.librarysystem.dao.impl.RentOrderDaoImpl;
import br.com.librarysystem.dao.impl.UserDaoImpl;
import br.com.librarysystem.services.BookService;
import br.com.librarysystem.services.RentService;
import br.com.librarysystem.services.UserService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

public class Run extends Application {

    private static Stage stage;

    static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        loadLogin();
    }

    public static void loadLogin() {
        try {
            UserDao userDao = new UserDaoImpl();

            FXMLLoader loader = new FXMLLoader();
            URL url = MainController.class.getResource("../fxml/Scene-Login.fxml");

            loader.setLocation(url);
            loader.setControllerFactory(type ->
                    type == LoginController.class
                            ? new LoginController(new UserService(userDao))
                            : createController(type));

            Parent parent = loader.load();
            Scene loginScene = new Scene(parent);

            stage.setTitle("library_system-Login");
            stage.setScene(loginScene);
            stage.show();

        } catch (MalformedURLException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } catch (IOException ex) {
            ex.printStackTrace();
            throw new RuntimeException(ex);
        }
    }

    public static void loadRegister() {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL url = MainController.class.getResource("../fxml/Scene-Singup.fxml");
            loader.setLocation(url);

            Parent parent = loader.load();
            Scene singupScene = new Scene(parent);

            stage.setTitle("library_system-Register");
            stage.setScene(singupScene);
            stage.show();

        } catch (MalformedURLException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } catch (IOException ex) {
            ex.printStackTrace();
            throw new RuntimeException(ex);
        }
    }

    public static void loadMainScene() {
        try {
            BookDao bookDao = new BookDaoImpl();
            UserDao userDao = new UserDaoImpl();
            RentOrderDao rentOrderDao = new RentOrderDaoImpl();

            BookService bookService = new BookService(bookDao);
            RentService rentService = new RentService(rentOrderDao, bookDao);
            UserService userService = new UserService(userDao);
            FXMLLoader loader = new FXMLLoader();
            URL url = MainController.class.getResource("../fxml/Scene-Main.fxml");
            loader.setLocation(url);
            loader.setControllerFactory(type ->
                    type == MainController.class
                            ? new MainController(bookService, rentService)
                            : createController(type));

            Parent parent = loader.load();
            Scene mainScene = new Scene(parent);

            stage.setTitle("library_system-Main");
            stage.setScene(mainScene);
            stage.show();

        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static void loadSearchScene() {
        try {
            BookDao bookDao = new BookDaoImpl();
            BookService bookService = new BookService(bookDao);

            FXMLLoader loader = new FXMLLoader();
            URL url = MainController.class.getResource("../fxml/Scene-Search.fxml");
            loader.setLocation(url);
            loader.setControllerFactory(type ->
                    type == SearchController.class
                            ? new SearchController(bookService)
                            : createController(type));

            Parent parent = loader.load();
            Scene mainScene = new Scene(parent);

            stage.setTitle("library_system-Search");
            stage.setScene(mainScene);
            stage.show();
        } catch (MalformedURLException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } catch (IOException ex) {
            ex.printStackTrace();
            throw new RuntimeException(ex);
        }
    }

    private static Object createController(Class<?> type) {
        if (type == LoginController.class) {
            return new LoginController(AppContext.userService);
        }
        if (type == MainController.class) {
            return new MainController(AppContext.bookService, AppContext.rentService);
        }
        if (type == RentalBookController.class) {
            return new RentalBookController(AppContext.rentService, AppContext.bookService);
        }
        if (type == ReturnBookController.class) {
            return new ReturnBookController(AppContext.rentService);
        }
        if (type == SearchController.class) {
            return new SearchController(AppContext.bookService);
        }
        if (type == SettingsController.class) {
            return new SettingsController(AppContext.userService);
        }
        if (type == StockController.class) {
            return new StockController(AppContext.bookService);
        }

        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "Controller sem construtor utilizável: " + type.getName()
                            + " — adicione um caso em createController().", e);
        }
    }
}
