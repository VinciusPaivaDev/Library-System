package br.com.librarysystem.context;

import br.com.librarysystem.dao.BookDao;
import br.com.librarysystem.dao.RentOrderDao;
import br.com.librarysystem.dao.UserDao;
import br.com.librarysystem.dao.impl.BookDaoImpl;
import br.com.librarysystem.dao.impl.RentOrderDaoImpl;
import br.com.librarysystem.dao.impl.UserDaoImpl;
import br.com.librarysystem.services.BookService;
import br.com.librarysystem.services.RentService;
import br.com.librarysystem.services.UserService;

public final class AppContext {

    private static final UserDao userDao   = new UserDaoImpl();
    private static final RentOrderDao rentDao = new RentOrderDaoImpl();
    private static final BookDao bookDao   = new BookDaoImpl();

    public static final UserService userService   = new UserService(userDao);
    public static final RentService rentService = new RentService(rentDao, bookDao);
    public static final BookService bookService   = new BookService(bookDao);

    private AppContext() { }

}
