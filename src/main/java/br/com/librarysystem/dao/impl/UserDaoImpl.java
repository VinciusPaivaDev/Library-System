package br.com.librarysystem.dao.impl;

import br.com.librarysystem.database.Database;
import br.com.librarysystem.dao.UserDao;
import br.com.librarysystem.exceptions.InsertDataException;
import br.com.librarysystem.exceptions.ReadException;
import br.com.librarysystem.exceptions.SearchFailedException;
import br.com.librarysystem.exceptions.UpdateException;
import br.com.librarysystem.model.entities.User;
import br.com.librarysystem.model.enums.UserLevel;
import br.com.librarysystem.model.enums.UserStatus;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl implements UserDao {

    public UserDaoImpl() {
    }


    @Override
    public User findById(Long id) {
        User user = null;
        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM Users WHERE Id=?");
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                if (resultSet == null) {
                    return user;
                }
                user = new User(
                        resultSet.getLong("Id"),
                        resultSet.getString("Name"),
                        resultSet.getObject("Birthday", LocalDate.class),
                        resultSet.getString("Email"),
                        resultSet.getString("Password"),
                        UserStatus.valueOf(resultSet.getString("UserStatus")),
                        UserLevel.valueOf(resultSet.getString("UserLevel"))
                );
            }

        } catch (SQLException e) {
            throw new SearchFailedException("Não foi possível buscar o usuário pelo ID informado.", e);
        }
        return user;
    }

    @Override
    public User findByEmail(String email) {
        User user = null;

        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM Users WHERE Email=?");
            preparedStatement.setString(1, email);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                user = new User(
                        resultSet.getLong("Id"),
                        resultSet.getString("Name"),
                        resultSet.getObject("Birthday", LocalDate.class),
                        resultSet.getString("Email"),
                        resultSet.getString("Password"),
                        UserStatus.valueOf(resultSet.getString("UserStatus")),
                        UserLevel.valueOf(resultSet.getString("UserLevel"))
                );
            }

        } catch (SQLException ex) {
            throw new SearchFailedException("Não foi possível buscar o usuário pelo e-mail informado.", ex);
        }

        return user;
    }

    @Override
    public void insert(User user) {
        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO Users (" +
                    "Name, Birthday, Email, Password, UserStatus, UserLevel) " +
                    "VALUES (?, ?, ?, ?, ?, ?)");

            preparedStatement.setString(1, user.getName());
            preparedStatement.setObject(2, user.getDateBirth());
            preparedStatement.setString(3, user.getEmail());
            preparedStatement.setString(4, user.getPassword());
            preparedStatement.setString(5, user.getUserStatus().name());
            preparedStatement.setString(6, user.getUserLevel().name());

            preparedStatement.executeUpdate();

        } catch (SQLException ex) {
            throw new InsertDataException("Não foi possível cadastrar o usuário.", ex);
        }
    }

    @Override
    public List<User> listAllUsers() {
        List<User> userList = new ArrayList<>();

        try (Connection connection = Database.getConnection()) {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT * FROM Users");

            while (resultSet.next()) {
                User user = new User(
                        resultSet.getLong("Id"),
                        resultSet.getString("Name"),
                        resultSet.getObject("Birthday", LocalDate.class),
                        resultSet.getString("Email"),
                        resultSet.getString("Password"),
                        UserStatus.valueOf(resultSet.getString("UserStatus")),
                        UserLevel.valueOf(resultSet.getString("UserLevel"))
                );

                userList.add(user);
            }

        } catch (SQLException ex) {
            throw new ReadException("Não foi possível carregar a lista de usuários.", ex);
        }

        return userList;
    }

    @Override
    public void update(User user) {
        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "UPDATE Users SET " +
                            "Name=?, Birthday=?, Email=?, Password=?, UserStatus=?, UserLevel=? " +
                        "WHERE Id=?");
            preparedStatement.setLong(7, user.getId());

            preparedStatement.setString(1, user.getName());
            preparedStatement.setObject(2, user.getDateBirth());
            preparedStatement.setString(3, user.getEmail());
            preparedStatement.setString(4, user.getPassword());
            preparedStatement.setString(5, user.getUserStatus().name());
            preparedStatement.setString(6, user.getUserLevel().name());

            preparedStatement.executeUpdate();

        } catch (SQLException ex) {
            throw new UpdateException("Não foi possível atualizar os dados do usuário.", ex);
        }
    }

    @Override
    public void delete(User user) {
        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM Users WHERE Email=?");
            preparedStatement.setString(1, user.getEmail());

            preparedStatement.executeUpdate();

        } catch (SQLException ex) {
            throw new UpdateException("Não foi possível excluir o usuário.", ex);
        }
    }
}
