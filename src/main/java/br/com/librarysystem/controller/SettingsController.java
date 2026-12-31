package br.com.librarysystem.controller;

import br.com.librarysystem.main.Run;
import br.com.librarysystem.model.entities.User;
import br.com.librarysystem.security.PasswordTools;
import br.com.librarysystem.services.UserService;
import br.com.librarysystem.session.Session;
import br.com.librarysystem.ui.dialog.DialogPassword;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class SettingsController {
    
    @FXML
    private TextField nameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private CheckBox deleteConfirmCheck;

    private UserService userService;

    private User loggedUser;

    public SettingsController(UserService userService) {
        this.userService = userService;
    }

    public void onUpdateName(ActionEvent actionEvent) {
        String confirmPassword = DialogPassword.isPasswordProvided();
        if (PasswordTools.validateHash(loggedUser.getPassword(), confirmPassword)) {
            String updatedName = nameField.getText();
            loggedUser.setName(updatedName);
            userService.updateUser(loggedUser);
        }
    }

    public void onUpdateEmail(ActionEvent actionEvent) {
        String confirmPassword = DialogPassword.isPasswordProvided();
        if (PasswordTools.validateHash(loggedUser.getPassword(), confirmPassword)) {
            String updatedEmail = emailField.getText();
            loggedUser.setEmail(updatedEmail);
            userService.updateUser(loggedUser);
        }
    }

    public void onUpdatePassword(ActionEvent actionEvent) {
        String confirmPassword = DialogPassword.isPasswordProvided();
        if (deleteConfirmCheck.isSelected()) {
            if (PasswordTools.validateHash(loggedUser.getPassword(), confirmPassword)) {
                String updatedPassword = PasswordTools.generateHash(passwordField.getText());
                loggedUser.setPassword(updatedPassword);
                userService.updateUser(loggedUser);
            }
        }
    }

    public void onDeleteAccount(ActionEvent actionEvent) {
        String confirmPassword = DialogPassword.isPasswordProvided();
        if (PasswordTools.validateHash(loggedUser.getPassword(), confirmPassword)) {
            userService.deleteUser(loggedUser);
            Run.loadLogin();
        }
    }

    @FXML
    private void initialize() {
        loggedUser = Session.getSessionUser();
    }
}
