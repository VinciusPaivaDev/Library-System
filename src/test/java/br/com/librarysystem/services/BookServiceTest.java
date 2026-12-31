package br.com.librarysystem.services;

import br.com.librarysystem.dao.BookDao;
import br.com.librarysystem.model.entities.Book;
import br.com.librarysystem.model.enums.BookGenre;
import br.com.librarysystem.model.enums.BookStatus;
import br.com.librarysystem.model.enums.IndicativeRating;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookDao bookDao;
    @InjectMocks
    private BookService bookService;

    @Test
    public void shouldFindBookByTitle() {
        bookService.findByTitle("Teste");
        Mockito.verify(bookDao).findByTitle("Teste");
    }

    @Test
    public void shouldRegisterBook() {
        Book testBook = createBookForTest();
        bookService.registerBook(testBook);
        Mockito.verify(bookDao).insert(testBook);
    }

    @Test
    @DisplayName("O tamanho da listagem de todos os livros tem que corresponder.")
    public void theSizeCorrespondsToTotalOfBooks() {
        Book testBook1 = createBookForTest();
        Book testBook2 = createBookForTest();
        Book testBook3 = createBookForTest();
        List<Book> testListBook = List.of(testBook1, testBook2, testBook3);

        when(bookService.allBooks()).thenReturn(testListBook);
        assertEquals(testListBook.size(), bookService.allBooks().size());
    }

    @Test
    @DisplayName("Falha ao validar um ISBN inválido.")
    public void theIsbnCodeShouldReturnFalse() {
        String invalidIsbn = randomInvalidIsbn();

        assertFalse(bookService.validIsbnCode(invalidIsbn));
    }

    @Test
    @DisplayName("Passa ao validar um ISBN válido.")
    public void theIsbnCodeShouldReturnTrue() {
        String validIsbn = randomValidIsbn();

        assertTrue(bookService.validIsbnCode(validIsbn));
    }

    private Book createBookForTest() {
        Random random = new Random();

        String[] titles = new String[]{"Programador", "Curso em Vídeo", "Código limpo", "Arquitetura Limpa"};
        String[] authors = new String[]{"Gustavo Guanabara", "Fábio Akita", "Robert C. Martin"};
        String[] publishers = new String[]{"Bugs", "Dev", "Coffee"};

        return new Book(999L, randomValidIsbn(),
                titles[random.nextInt(titles.length)],
                authors[random.nextInt(authors.length)],
                publishers[random.nextInt(publishers.length)], LocalDate.now(),
                IndicativeRating.TEN, BookGenre.ACTION, BookStatus.IN_STOCK, 1);
    }

    private String randomValidIsbn() {
        Random random = new Random();
        String[] validIsbns = new String[]{"9788512345673", "9780306406157",
                "9788535902778", "9780140449136", "9780000000002"
                , "9780571225101", "9791234567896"};
        return validIsbns[random.nextInt(validIsbns.length)];
    }

    private String randomInvalidIsbn() {
        Random random = new Random();
        String[] invalidIsbns = new String[]{"9788512345674", "9780306406158",
                "9780140449137", "9780571225102", "9788535902770"
                , "9791234567895", "9780000000003"};
        return invalidIsbns[random.nextInt(invalidIsbns.length)];
    }

}