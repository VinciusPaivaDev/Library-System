package br.com.librarysystem.services;

import br.com.librarysystem.dao.BookDao;
import br.com.librarysystem.dao.RentOrderDao;
import br.com.librarysystem.dao.impl.RentOrderDaoImpl;
import br.com.librarysystem.model.entities.Book;
import br.com.librarysystem.model.entities.RentOrder;
import br.com.librarysystem.model.entities.User;
import br.com.librarysystem.model.enums.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RentServiceTest {

    static DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Mock private RentOrderDao rentDao;
    @Mock private BookDao bookDao;
    @InjectMocks private RentService rentService;

    @Test
    public void rentalMustBeInOpenStatus() {
        User user = new User(100L, "Tester", LocalDate.parse("27/07/2001", fmt),
                        "joao.silva@gmail.com", "Senha#123", UserStatus.GREEN, UserLevel.COMMON);
        LocalDate deadline = LocalDate.now().plusDays(5);
        List<Long> booksId = List.of(310L);
        RentOrder rentOrder = createRentOrderForTest();
        Book book = new Book(310L, "", "Livro qualquer", "Escritor", "A Pub",
                                LocalDate.parse("10/03/2014", fmt), IndicativeRating.TEN,
                                BookGenre.ACTION, BookStatus.AVAILABLE, 4);

        when(rentDao.findRentByUserId(user.getId())).thenReturn(List.of(rentOrder));
        when(bookDao.findById(310L)).thenReturn(book);

        rentService.rentBooks(user, deadline, booksId);
        Long bookId = rentService.findRent(user.getId()).getFirst().getBookID();
        assertEquals(booksId.getFirst(), bookId);
        RentalStatus rentalStatus = rentService.findRent(user.getId()).getFirst().getRentalStatus();
        assertEquals(RentalStatus.OPEN, rentalStatus);

    }

    @Test
    void shouldReturnTrueWhenTimeOut() {
        // arrange
        RentOrder rentOrder = new RentOrder(100L, 1L, 23L,
                LocalDate.parse("10/11/2026", fmt),
                LocalDate.parse("10/11/2026", fmt), 1,
                RentalStatus.OPEN, new BigDecimal("7.99"));
        // act
        boolean expired = rentService.rentExpired(rentOrder, LocalDate.parse("11/11/2026", fmt));
        // assert
        assertTrue(expired);
    }

    @Test
    void MustReturnTwentyDays() {
        // arrange
        LocalDate startDate = LocalDate.parse("30/11/2026", fmt);
        LocalDate endDate = LocalDate.parse("10/11/2026", fmt);
        // act
        long intervalOfDays = rentService.daysRentExpired(endDate, startDate);
        // assert
        assertEquals(20, intervalOfDays);
    }

    private RentOrder createRentOrderForTest() {
        return new RentOrder(44L, 100L, 310L, LocalDate.now(),
                LocalDate.now().plusDays(5), 1,
                RentalStatus.OPEN, BigDecimal.valueOf(10.00));
    }
}