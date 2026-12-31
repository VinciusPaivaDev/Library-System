package br.com.librarysystem.services;

import br.com.librarysystem.dao.UserDao;
import br.com.librarysystem.model.entities.User;
import br.com.librarysystem.model.enums.UserLevel;
import br.com.librarysystem.model.enums.UserStatus;
import br.com.librarysystem.security.PasswordTools;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDao userDao;
    @InjectMocks
    private UserService userService;

    private final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Test
    public void passWhenRegisteringValidUser() {
        User user = createUserForTest();
        userService.registerNewUser(user);
        Mockito.verify(userDao).insert(user);
    }

    @Test
    public void shouldFailWhenRegisteringUserWithInvalidEmail() {
        User user = createUserForTest();
        user.setEmail(generateInvalidEmail());
        userService.registerNewUser(user);
        Mockito.verify(userDao).insert(user);
    }

    @Test
    public void shouldFailWhenRegisteringUserWithInvalidPassword() {
        User user = createUserForTest();
        user.setPassword(generateInvalidPassword());
        userService.registerNewUser(user);
        Mockito.verify(userDao).insert(user);
    }

    @Test
    @DisplayName("Teste de login")
    public void loggedUserMustBeEqualATestUser() {
        User testUser = createUserForTest();
        String email = testUser.getEmail();
        String password = testUser.getPassword();
        testUser.setPassword(PasswordTools.generateHash(password));

        when(userDao.findByEmail(email)).thenReturn(testUser);
        User loggedUser = userService.userLogin(email, password);

        assertEquals(testUser, loggedUser);
    }

    @Test
    @DisplayName("Teste do update")
    public void nameShouldBeUpdatedToTester() {
        User user = createUserForTest();

        when(userDao.findByEmail(user.getEmail())).thenReturn(user);
        user.setName("Tester");
        userService.updateUser(user);

        String respost = userService.searchUser(user.getEmail()).getName();
        assertEquals("Tester", respost);
    }

    @Test
    @DisplayName("Teste de remoção de user")
    public void userShouldBeRemovedAndReturnNull() {
        User user = createUserForTest();
        userService.deleteUser(user);
        Mockito.verify(userDao).delete(user);
    }

    private User createUserForTest() {
        Random random = new Random();

        long[] ids = new long[]{21L, 56L, 81L, 94L, 74L, 25L};
        String[] names = new String[]{"Gustavo Guanabara", "Fábio Akita", "Robert C. Martin"};
        String[] birthdates = new String[]{"14/03/1987", "02/11/1994", "27/07/2001",
                                    "09/01/1978", "31/12/1999"};
        return new User(ids[random.nextInt(ids.length)],
                                names[random.nextInt(names.length)],
                LocalDate.parse(birthdates[random.nextInt(5)], FMT), generateValidEmail(),
                generateValidPassword(),
                UserStatus.GREEN, UserLevel.COMMON);
    }

    private String generateValidEmail() {
        Random random = new Random();
        String[] emails = new String[]{"joao.silva@gmail.com",
                "maria_oliveira@empresa.com.br",
                "contato@loja-online.net",
                "fulano123@subdominio.org",
                "a.b.c@servidor.io"};

        return emails[random.nextInt(emails.length)];
    }

    private String generateInvalidEmail() {
        Random random = new Random();
        String[] emails = new String[]{"joao.gmail.com",
                "maria@",
                "@empresa.com",
                "pedro@empresa",
                "ana@@empresa.com"};

        return emails[random.nextInt(emails.length)];
    }

    private String generateValidPassword() {
        Random random = new Random();
        String[] passwords = new String[]{"Senha@2026",
                "Meu#Cafe99",
                "Troc4r!senha",
                "Chuva$Azul7",
                "N3v3r%F4il"};

        return passwords[random.nextInt(passwords.length)];
    }

    private String generateInvalidPassword() {
        Random random = new Random();
        String[] passwords = new String[]{"123456",
                "password",
                "abcdefgh",
                "Maria2024",
                "A@1b"};

        return passwords[random.nextInt(passwords.length)];
    }
}