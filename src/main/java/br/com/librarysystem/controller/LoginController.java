package br.com.librarysystem.controller;

import br.com.librarysystem.main.Run;
import br.com.librarysystem.session.Session;
import br.com.librarysystem.model.entities.User;
import br.com.librarysystem.services.UserService;
import br.com.librarysystem.ui.dialog.WarningWindow;
import javafx.fxml.FXML;
import javafx.scene.control.*;


public class LoginController {

    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField passwordDisplayedField;
    @FXML
    private Label messageLabel;
    @FXML
    private CheckBox checkPassword;

    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @FXML
    private void showPassword() {
        // verifica se a checkBox "mostrar senha" esta marcada
        if (checkPassword.isSelected()) {
            passwordDisplayedField.setText(passwordField.getText());
            passwordField.setVisible(false);
            passwordDisplayedField.setVisible(true);
        }
        if (!checkPassword.isSelected()) {
            passwordField.setText(passwordDisplayedField.getText());
            passwordField.setVisible(true);
            passwordDisplayedField.setVisible(false);
        }

    }

    @FXML
    private void login() {
        // verifica se tem um campo vazio
        if (loginIsEmpty()) {
            throw new RuntimeException("Campo vazio");
        }

        String emailLogin = emailField.getText();
        String passwordLogin;
        // garantir login mesmo com senha em exibicao
        if (checkPassword.isSelected()) {
            passwordLogin = passwordDisplayedField.getText();
        } else {
            passwordLogin = passwordField.getText();
        }

        try {
            User loggedUser = userService.userLogin(emailLogin, passwordLogin);
            Session.createSession(loggedUser);
            Run.loadMainScene();

        } catch (Exception e) {
            messageLabel.setText(e.getMessage());
            messageLabel.setVisible(true);
            messageLabel.setManaged(true);
            throw new RuntimeException("Erro ao carregar a pagina");
        }

    }

    @FXML
    public void showSignup() {
        // mostra a tela de cadastro
        Run.loadRegister();
    }

    private boolean loginIsEmpty() {
        if (emailField.getText().isEmpty()) {
            WarningWindow.openWarningWindow("Campo email vazio", "O campo email não pode ser vazio!");

            return true;
        }

        if (passwordField.getText().isEmpty()) {
            WarningWindow.openWarningWindow("Campo senha vazio", "O campo senha não pode ser vazio!");

            return true;
        }

        return false;
    }
}
