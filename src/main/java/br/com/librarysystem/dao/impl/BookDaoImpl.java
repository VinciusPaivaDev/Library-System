package br.com.librarysystem.dao.impl;

import br.com.librarysystem.database.Database;
import br.com.librarysystem.dao.BookDao;
import br.com.librarysystem.exceptions.InsertDataException;
import br.com.librarysystem.exceptions.ReadException;
import br.com.librarysystem.exceptions.SearchFailedException;
import br.com.librarysystem.exceptions.UpdateException;
import br.com.librarysystem.model.entities.Book;
import br.com.librarysystem.model.enums.BookGenre;
import br.com.librarysystem.model.enums.BookStatus;
import br.com.librarysystem.model.enums.IndicativeRating;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
    Essa é classe que Implementa o BookDao, para poder lidar com tipos LocalDate e Enum
    foi necessário e adequado o uso de getObject e setObject da API JDBC.

    E para a busca de livros julguei como correto e prático buscar pelo o código ISBN
    provavelmente não é o ideal, mas por hora será assim.
 */

public class BookDaoImpl implements BookDao {

    public BookDaoImpl() {

    }

    @Override
    public Book findById(Long id) {
        Book book = null;

        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM Books WHERE Id=?");
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                book = new Book(resultSet.getLong("Id"),
                        resultSet.getString("Isbn"),
                        resultSet.getString("Title"),
                        resultSet.getString("Author"),
                        resultSet.getString("Publisher"),
                        resultSet.getObject("ReleaseDate", LocalDate.class),
                        IndicativeRating.fromIndicativeRating(resultSet.getInt("RecommendAge")),
                        BookGenre.valueOf(resultSet.getString("BookGenre")),
                        BookStatus.valueOf(resultSet.getString("BookStatus")),
                        resultSet.getInt("BookQuantity")
                );
            }

        } catch (SQLException ex) {
            throw new SearchFailedException("Não foi possível buscar o livro pelo ID informado.", ex);
        }

        return book;
    }

    @Override
    public Book findByIsbn(String isbn) {
        Book book = null;

        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM Books WHERE Isbn=?");
            preparedStatement.setString(1, isbn);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                book = new Book(resultSet.getLong("Id"),
                        resultSet.getString("Isbn"),
                        resultSet.getString("Title"),
                        resultSet.getString("Author"),
                        resultSet.getString("Publisher"),
                        resultSet.getObject("ReleaseDate", LocalDate.class),
                        IndicativeRating.fromIndicativeRating(resultSet.getInt("RecommendAge")),
                        BookGenre.valueOf(resultSet.getString("BookGenre")),
                        BookStatus.valueOf(resultSet.getString("BookStatus")),
                        resultSet.getInt("BookQuantity")
                );
            }

        } catch (SQLException ex) {
            throw new SearchFailedException("Não foi possível buscar o livro pelo ISBN informado.", ex);
        }

        return book;
    }

    @Override
    public List<Book> findByTitle(String title) {
        List<Book> bookList = new ArrayList<>();

        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM Books WHERE Title=?");
            preparedStatement.setString(1, title);
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                bookList.add(new Book(resultSet.getLong("Id"),
                        resultSet.getString("Isbn"),
                        resultSet.getString("Title"),
                        resultSet.getString("Author"),
                        resultSet.getString("Publisher"),
                        resultSet.getObject("ReleaseDate", LocalDate.class),
                        IndicativeRating.fromIndicativeRating(resultSet.getInt("RecommendAge")),
                        BookGenre.valueOf(resultSet.getString("BookGenre")),
                        BookStatus.valueOf(resultSet.getString("BookStatus")),
                        resultSet.getInt("BookQuantity")
                ));
            }

        } catch (SQLException ex) {
            throw new SearchFailedException("Não foi possível buscar livros pelo título informado.", ex);
        }

        return bookList;
    }

    @Override
    public List<Book> findByAuthor(String author) {
        List<Book> bookList = new ArrayList<>();

        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM Books WHERE Author=?");
            preparedStatement.setString(1, author);
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                bookList.add(new Book(resultSet.getLong("Id"),
                        resultSet.getString("Isbn"),
                        resultSet.getString("Title"),
                        resultSet.getString("Author"),
                        resultSet.getString("Publisher"),
                        resultSet.getObject("ReleaseDate", LocalDate.class),
                        IndicativeRating.fromIndicativeRating(resultSet.getInt("RecommendAge")),
                        BookGenre.valueOf(resultSet.getString("BookGenre")),
                        BookStatus.valueOf(resultSet.getString("BookStatus")),
                        resultSet.getInt("BookQuantity")
                ));
            }

        } catch (SQLException ex) {
            throw new SearchFailedException("Não foi possível buscar livros pelo autor informado.", ex);
        }

        return bookList;
    }

    @Override
    public void insert(Book book) {
        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO Books (" +
                    "Isbn, Title, Author, Publisher, ReleaseDate, RecommendAge, BookGenre, BookStatus, BookQuantity) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");

            preparedStatement.setString(1, book.getIsbn());
            preparedStatement.setString(2, book.getTitle());
            preparedStatement.setString(3, book.getAuthor());
            preparedStatement.setString(4, book.getPublisher());
            preparedStatement.setObject(5, book.getReleaseDate());
            preparedStatement.setInt(6, book.getRecommendAge().getIdadeMinima());
            preparedStatement.setString(7, book.getGenre().name());
            preparedStatement.setObject(8, book.getStatus().name());
            preparedStatement.setInt(9, book.getQuantity());

            preparedStatement.executeUpdate();

        } catch (SQLException ex) {
            throw new InsertDataException("Não foi possível cadastrar o livro.", ex);
        }
    }

    @Override
    public List<Book> getAllBook() {
        List<Book> books = new ArrayList<>();

        try (Connection connection = Database.getConnection()) {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT * FROM Books");

            while (resultSet.next()) {
                Book book = new Book(resultSet.getLong("Id"),
                        resultSet.getString("Isbn"),
                        resultSet.getString("Title"),
                        resultSet.getString("Author"),
                        resultSet.getString("Publisher"),
                        resultSet.getObject("ReleaseDate", LocalDate.class),
                        IndicativeRating.fromIndicativeRating(resultSet.getInt("RecommendAge")),
                        BookGenre.valueOf(resultSet.getString("BookGenre")),
                        BookStatus.valueOf(resultSet.getString("BookStatus")),
                        resultSet.getInt("BookQuantity")
                );

                books.add(book);
            }

        } catch (SQLException ex) {
            throw new ReadException("Não foi possível carregar a lista de livros.", ex);
        }

        return books;
    }

    @Override
    public void update(Book book) {
        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "UPDATE Books SET " +
                            "Title=?, Author=?, Publisher=?, " +
                            "ReleaseDate=?, RecommendAge=?, BookGenre=?, BookStatus=?, " +
                            "BookQuantity=? " +
                        "WHERE Isbn=?");
            preparedStatement.setString(1, book.getTitle());
            preparedStatement.setString(2, book.getAuthor());
            preparedStatement.setString(3, book.getPublisher());
            preparedStatement.setObject(4, book.getReleaseDate());
            preparedStatement.setInt(5, book.getRecommendAge().getIdadeMinima());
            preparedStatement.setString(6, book.getGenre().name());
            preparedStatement.setString(7, book.getStatus().name());
            preparedStatement.setInt(8, book.getQuantity());

            preparedStatement.setString(9, book.getIsbn());

            // faz updates das informações
            preparedStatement.executeUpdate();

        } catch (SQLException ex) {
            throw new UpdateException("Não foi possível atualizar os dados do livro.", ex);
        }
    }

    @Override
    public void delete(Book book) {
        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM Books WHERE Isbn=?");
            preparedStatement.setString(1, book.getIsbn());

            preparedStatement.executeUpdate();

        } catch (SQLException ex) {
            throw new UpdateException("Não foi possível excluir o livro.", ex);
        }
    }
}
