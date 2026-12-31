package br.com.librarysystem.controller;

import br.com.librarysystem.main.Run;
import br.com.librarysystem.dao.UserDao;
import br.com.librarysystem.dao.impl.UserDaoImpl;
import br.com.librarysystem.model.entities.User;
import br.com.librarysystem.security.EmailTools;
import br.com.librarysystem.security.PasswordTools;
import br.com.librarysystem.services.UserService;
import br.com.librarysystem.session.Session;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.text.Normalizer;
import java.time.LocalDate;

// adicionar a possibilidade de ver a senha digitada

public class SingupController {

    @FXML
    private TextField nameField;
    @FXML
    private DatePicker birthDateField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label messageLabel;

    private final UserService userService;

    public SingupController() {
        UserDao userDao = new UserDaoImpl();
        userService = new UserService(userDao);
    }

    public void register() {
        if (!userDataIsBlank()) {
            if (userDataIsCorrect()) {
                String name = nameField.getText();
                LocalDate birthdate = birthDateField.getValue();
                String email = emailField.getText();
                String password = PasswordTools.generateHash(passwordField.getText());

                User user = new User(name, birthdate, email, password);
                userService.registerNewUser(user);
                Session.createSession(user);

                Run.loadMainScene();
            }
        }

    }

    private boolean userDataIsBlank() {
        visibility(messageLabel, false);
        if (nameField.getText().isBlank()) {
            messageLabel.setText("Campo nome vazio! Por favor insira seu nome.");
            visibility(messageLabel, true);
            return true;
        }
        if (birthDateField.getValue() == null) {
            messageLabel.setText("Data de aniversário não informada!");
            visibility(messageLabel, true);
            return true;
        }
        if (emailField.getText().isBlank()) {
            messageLabel.setText("Campo email vazio! Por favor insira seu email.");
            visibility(messageLabel, true);
            return true;
        }
        if (passwordField.getText().isBlank()) {
            messageLabel.setText("Campo senha vazio! Por favor insira sua senha.");
            visibility(messageLabel, true);
            return true;
        }

        visibility(messageLabel, false);
        return false;
    }

    private boolean userDataIsCorrect() {
        visibility(messageLabel, false);
        String normalizedName = normalizeString(nameField.getText());
        if (normalizedName.length() < 1 || normalizedName.length() > 255) {
            messageLabel.setText("Nome inválido!");
            visibility(messageLabel, true);
            return false;
        }
        // se a data não for aceita ela entra no if
        if (!isValidDate(birthDateField.getValue())) {
            messageLabel.setText("Data de aniversário inserida não é válida!");
            visibility(messageLabel, true);
            return false;
        }
        // caso não seja email valido, vai entrar no if
        if (!EmailTools.isValidEmail(emailField.getText())) {
            messageLabel.setText("Email inválido! Por favor insira um email válido.");
            visibility(messageLabel, true);
            return false;
        }
        // se a senha for diferente de forte ele entra no if
        if (!PasswordTools.isStrongPassword(passwordField.getText())) {
            messageLabel.setText("Senha muito fraca! Insira uma senha mais forte.");
            visibility(messageLabel, true);
            return false;
        }

        visibility(messageLabel, false);
        return true;
    }

    private boolean isValidDate(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            return false;
        }
        if (LocalDate.now().getYear() - date.getYear() < 10) {
            return false;
        }
        return true;
    }

    private static String normalizeString(String originalWord) {
        String normalizedString = Normalizer.normalize(originalWord.trim(), Normalizer.Form.NFC);
        normalizedString = normalizedString.trim();
        normalizedString = normalizedString.replaceAll("\\s+", " ");

        return normalizedString;
    }

    private void visibility(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    public void showLogin() {
        Run.loadLogin();
    }
}
