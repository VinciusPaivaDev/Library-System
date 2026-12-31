package br.com.librarysystem.services;

import br.com.librarysystem.dao.BookDao;
import br.com.librarysystem.model.entities.Book;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class BookService {

    private final BookDao bookDao;

    public BookService(BookDao bookDao) {
        this.bookDao = bookDao;
    }

    public List<Book> betterSearch(String word) {
        List<Book> bookStockList = bookDao.getAllBook();
        List<Book> matched = new ArrayList<>();
        String wordNormalized = Normalizer.normalize(word, Normalizer.Form.NFC);

        for (Book book: bookStockList) {
            if (wordNormalized.contains(book.getTitle())) {
                matched.add(book);
            }
            if (wordNormalized.contains(book.getAuthor())) {
                matched.add(book);
            }
            if (wordNormalized.contains(book.getPublisher())) {
                matched.add(book);
            }
        }

        return matched;
    }

    public Book findById(Long id) {
        return bookDao.findById(id);
    }

    public Book findByIsbn(String isbn) {
        return bookDao.findByIsbn(isbn);
    }

    public List<Book> findByTitle(String title) {
        return bookDao.findByTitle(title);
    }

    public List<Book> findByAuthor(String author) {
        return bookDao.findByAuthor(author);
    }

    public void registerBook(Book book) {
        // adicionar validacao de livro
        bookDao.insert(book);
    }

    public List<Book> allBooks() {
        return bookDao.getAllBook();
    }

    public void updateDataBook(Book book) {
        if (bookDao.findByIsbn(book.getIsbn()) == null) {
            throw new IllegalStateException("Livro não está cadastrado!");
        }
        bookDao.update(book);
    }

    public void deleteBook(Book book) {
        if (bookDao.findByIsbn(book.getIsbn()) == null) {
            throw new IllegalStateException("Livro não está cadastrado!");
        }

        bookDao.delete(book);
    }

    public boolean validIsbnCode(String isbn) {
        /*
            Essa conta válida o digito verificador, não se é um livro existente.
            A conta para verificar o ISBN code é multiplicar alternadamente(entre 1 e 3)
            cada digito até o decimo 13⁰ digito.
            Uma vez com o todos os numeros multiplicados,devemos somar todos eles e dividir por 10.
            O resto da  divisão tem que ser 0, indicando divisivel por 10.
         */
        if (isbn == null) {
            return false;
        }
        if (isbn.length() != 13) {
            return false;
        }

        int[] isbnInt = new int[13];
        for (int i = 0; i < isbn.length(); i++) {
            // ignora o que não for digito, mas pode dar problema com outro alfabetos
            if (!Character.isDigit(isbn.charAt(i))) {
                return false;
            }
            isbnInt[i] = Character.getNumericValue(isbn.charAt(i));
        }

        int total = 0;
        for (int i = 0; i < 13; i++) {
            if ((i + 1) % 2 == 0) {
                isbnInt[i] *= 3;
            }
            total += isbnInt[i];
        }
        // o resto deve corresponder a 0 indicando um numero divisivel por 10
        return total % 10 == 0;
    }
}
