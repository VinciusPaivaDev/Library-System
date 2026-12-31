package br.com.librarysystem.session;

import br.com.librarysystem.model.entities.User;

public class Session {

    private static User sessionUser = null;
    private static String initialWord;

    private Session(User sessionUser) {
        this.sessionUser = sessionUser;
    }
    // getters e setters
    public static User getSessionUser() {
        return sessionUser;
    }

    public static String getInitialWord() {
        return initialWord;
    }

    public static void setInitialWord(String initialWord) {
        Session.initialWord = initialWord;
    }

    public static void createSession(User user) {
        if (sessionUser == null) {
            new Session(user);
        }
    }

    public static void updateUser(User user) {
        sessionUser = user;
    }


}
