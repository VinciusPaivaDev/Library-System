package br.com.librarysystem.security;

import java.util.regex.Pattern;

public class EmailTools {

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // valida a formatação da maior parte dos emails
    public static boolean isValidEmail(String email) {
        return EMAIL.matcher(email).matches();
    }
}
