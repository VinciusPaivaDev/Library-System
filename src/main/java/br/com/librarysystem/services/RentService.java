package br.com.librarysystem.services;

import br.com.librarysystem.database.Database;
import br.com.librarysystem.dao.BookDao;
import br.com.librarysystem.dao.RentOrderDao;
import br.com.librarysystem.model.entities.*;
import br.com.librarysystem.model.enums.RentalStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class RentService {

    private final RentOrderDao rentDao;
    private final BookDao bookDao;

    public RentService(RentOrderDao rentDao, BookDao bookDao) {
        this.rentDao = rentDao;
        this.bookDao = bookDao;
    }

    public Long bookId(String isbn) {
        return bookDao.findByIsbn(isbn).getBookId();
    }

    public List<RentOrder> findRent(Long userId) {
        return rentDao.findRentByUserId(userId);
    }

    public void createNewRent(RentOrder rentOrder) {
        rentDao.insertRentOrder(rentOrder);
    }

    public List<RentOrder> listAllRent() {
        return rentDao.allRents();
    }

    public void updateRent(List<RentOrder> rentOrder) {
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);

            for (RentOrder order: rentOrder) {
                rentDao.update(order);
            }
            connection.commit();
            
            connection.setAutoCommit(true);
            
        } catch (SQLException ex) {
            throw new RuntimeException();
        }
    }

    public void deleteRent(RentOrder rentOrder) {
        rentDao.delete(rentOrder);
    }
    // métodos para serviço de alguel
    public void returnBook(Long userId, String bookIsbn) {
        List<RentOrder> rentOrderList = findOpenRents(userId);
        for (RentOrder order: rentOrderList) {
            Book rentedBook = bookDao.findByIsbn(bookIsbn);
            if (order.getBookID().equals(rentedBook.getBookId())) {
                rentedBook.setQuantity(rentedBook.getQuantity() + order.getBookQuantity());
                bookDao.update(rentedBook);

                order.setRentalStatus(RentalStatus.COMPLETED);
                rentDao.update(order);
            }
        }
    }

    public List<RentOrder> findOpenRents(Long userId) {
        List<RentOrder> rentOrders = rentDao.findRentByUserId(userId);
        List<RentOrder> openRentOrders = new ArrayList<>();
        for (RentOrder r: rentOrders) {
            if (r.getRentalStatus().equals(RentalStatus.OPEN)) {
                openRentOrders.add(r);
            }
        }

        return openRentOrders;
    }

    public void rentBooks(User logged, LocalDate deadline, List<Long> booksId) {
        for (Long ids: booksId) {
            RentOrder rentOrder = new RentOrder(logged.getId(),
                                        ids, deadline, 1, "10.00");
            rentDao.insertRentOrder(rentOrder);
            
            Book book = bookDao.findById(ids);
            book.setQuantity(book.getQuantity() - 1);
            bookDao.update(book);
        }
    }

    public boolean rentExpired(RentOrder rentOrder, LocalDate nowDate) {
        LocalDate deadline = rentOrder.getDeadline();

        if (rentOrder.getRentalStatus().equals(RentalStatus.LATED)) {
            return true;
        }
        if (rentOrder.getRentalStatus().equals(RentalStatus.OPEN)) {
            if (daysRentExpired(deadline, nowDate) > 0) {
                return true;
            }
        }

        return false;
    }

    public long daysRentExpired(LocalDate deadline, LocalDate nowDate) {
        if (nowDate.isAfter(deadline)) {
            return ChronoUnit.DAYS.between(deadline, nowDate);
        }
        return 0;
    }

}
