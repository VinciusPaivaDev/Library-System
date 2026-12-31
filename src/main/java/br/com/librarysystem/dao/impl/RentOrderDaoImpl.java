package br.com.librarysystem.dao.impl;

import br.com.librarysystem.database.Database;
import br.com.librarysystem.dao.RentOrderDao;
import br.com.librarysystem.exceptions.InsertDataException;
import br.com.librarysystem.exceptions.ReadException;
import br.com.librarysystem.exceptions.SearchFailedException;
import br.com.librarysystem.exceptions.UpdateException;
import br.com.librarysystem.model.entities.RentOrder;
import br.com.librarysystem.model.enums.RentalStatus;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RentOrderDaoImpl implements RentOrderDao {

    public RentOrderDaoImpl() {

    }

    @Override
    public List<RentOrder> findRentByUserId(Long userId) {
        List<RentOrder> list = new ArrayList<>();
        RentOrder rentOrder;

        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM RentOrders WHERE UserId=?");
            preparedStatement.setLong(1, userId);
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                rentOrder = new RentOrder(
                        resultSet.getLong("Id"),
                        resultSet.getLong("UserId"),
                        resultSet.getLong("BookId"),
                        resultSet.getObject("StartRent", LocalDate.class),
                        resultSet.getObject("Deadline", LocalDate.class),
                        resultSet.getInt("BookQuantity"),
                        RentalStatus.valueOf(resultSet.getString("RentalStatus")),
                        resultSet.getBigDecimal("Price")
                );
                list.add(rentOrder);
            }

        } catch (SQLException ex) {
            throw new SearchFailedException("Não foi possível buscar os aluguéis do usuário pelo ID informado.", ex);
        }

        return list;
    }

    @Override
    public void insertRentOrder(RentOrder rentOrder) {
        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO RentOrders (" +
                    "UserId, BookId, StartRent, Deadline, BookQuantity, RentalStatus, Price) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)");

            preparedStatement.setLong(1, rentOrder.getUserId());
            preparedStatement.setLong(2, rentOrder.getBookID());
            preparedStatement.setObject(3, rentOrder.getStartRent());
            preparedStatement.setObject(4, rentOrder.getDeadline());
            preparedStatement.setInt(5, rentOrder.getBookQuantity());
            preparedStatement.setString(6, rentOrder.getRentalStatus().name());
            preparedStatement.setBigDecimal(7, rentOrder.getUnitPrice());

            preparedStatement.executeUpdate();

        } catch (SQLException ex) {
            throw new InsertDataException("Não foi possível cadastrar o aluguel.", ex);
        }
    }

    @Override
    public List<RentOrder> allRents() {
        List<RentOrder> rentOrderList = new ArrayList<>();

        try (Connection connection = Database.getConnection()) {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT * FROM RentOrders");

            while (resultSet.next()) {
                RentOrder rentOrder = new RentOrder(
                        resultSet.getLong("Id"),
                        resultSet.getLong("UserId"),
                        resultSet.getLong("BookId"),
                        resultSet.getObject("StartRent", LocalDate.class),
                        resultSet.getObject("Deadline", LocalDate.class),
                        resultSet.getInt("BookQuantity"),
                        RentalStatus.enumCorresponding(resultSet.getString("RentalStatus")),
                        resultSet.getBigDecimal("Price")
                );
                rentOrderList.add(rentOrder);
            }
        } catch (SQLException ex) {
            throw new ReadException("Não foi possível carregar a lista de aluguéis.", ex);
        }

        return rentOrderList;
    }

    @Override
    public void update(RentOrder rentOrder) {
        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(
                        "UPDATE RentOrders SET " +
                                "UserId = ?, BookId = ?, StartRent = ?, Deadline = ?, " +
                                "BookQuantity = ?, RentalStatus = ?, Price = ? " +
                            "WHERE Id = ?"
            );
            preparedStatement.setLong(8, rentOrder.getId());

            preparedStatement.setLong(1, rentOrder.getUserId());
            preparedStatement.setLong(2, rentOrder.getBookID());
            preparedStatement.setObject(3, rentOrder.getStartRent());
            preparedStatement.setObject(4, rentOrder.getDeadline());
            preparedStatement.setInt(5, rentOrder.getBookQuantity());
            preparedStatement.setString(6, rentOrder.getRentalStatus().name());
            preparedStatement.setBigDecimal(7, rentOrder.getUnitPrice());

            preparedStatement.executeUpdate();
        } catch (SQLException ex) {
            throw new UpdateException("Não foi possível atualizar os dados do aluguel.", ex);
        }
    }

    @Override
    public void delete(RentOrder rentOrder) {
        try (Connection connection = Database.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM RentOrders WHERE Id=?");

            preparedStatement.executeUpdate();

        } catch (SQLException ex) {
            throw new UpdateException("Não foi possível excluir o aluguel.", ex);
        }
    }

}
