package br.com.librarysystem.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailToolsTest {

    @Test
    public void shouldAcceptValidEmail() {
        String validEmail = "joao.silva@gmail.com";

        assertTrue(EmailTools.isValidEmail(validEmail));
    }

    @Test
    public void shouldRejectEmailWithoutDomain() {
        String noValidEmail = "dadsdsa@";

        assertFalse(EmailTools.isValidEmail(noValidEmail));
    }
}