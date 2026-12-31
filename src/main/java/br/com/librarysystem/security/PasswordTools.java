package br.com.librarysystem.security;

import at.favre.lib.crypto.bcrypt.BCrypt;

import java.util.regex.Pattern;

public class PasswordTools {

    private static final Pattern STRONG_PASSWORD = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$");

    public static String generateHash(String noHashPassword) {
        // se a senha for forte ele retorna ela
        if (isStrongPassword(noHashPassword)) {
            return BCrypt.withDefaults().hashToString(12, noHashPassword.toCharArray());
        }
        throw new RuntimeException("A senha é muito fraca!");
    }

    public static boolean validateHash(String hashPassword, String noHashPassword) {
        if (hashPassword == null || noHashPassword == null) {
            return false;
        }
        return BCrypt.verifyer().verify(noHashPassword.toCharArray(), hashPassword).verified;
    }

    public static boolean isStrongPassword(String noHashPassword) {
        return STRONG_PASSWORD.matcher(noHashPassword).matches();
    }
}
