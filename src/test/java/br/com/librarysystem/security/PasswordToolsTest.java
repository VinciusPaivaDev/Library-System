package br.com.librarysystem.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordToolsTest {

    @Test
    public void shouldReturnFalseForWeakPassword() {
        String weakPassword = "senha123";

        assertFalse(PasswordTools.isStrongPassword(weakPassword));
    }

    @Test
    public void shouldReturnTrueForStrongPassword() {
        String strongPassword = "@Senha123";

        assertTrue(PasswordTools.isStrongPassword(strongPassword));
    }
}