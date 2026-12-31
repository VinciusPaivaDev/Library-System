package br.com.librarysystem.services;

import br.com.librarysystem.dao.UserDao;
import br.com.librarysystem.model.entities.User;
import br.com.librarysystem.model.enums.UserStatus;
import br.com.librarysystem.security.PasswordTools;

public class UserService {

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    // métodos

    public void registerNewUser(User user) {
        // colocar logica para ver se o usuario existe
        userDao.insert(user);
    }

    public User userLogin(String email, String password) {
        User user = userDao.findByEmail(email);
        if (PasswordTools.validateHash(user.getPassword(), password)) {
            return user;
        }
        throw new RuntimeException("Email ou Senha incorreta!");
    }

    public User searchUser(String email) {
        return userDao.findByEmail(email);
    }

    public void updateUser(User updatedUser) {
        userDao.update(updatedUser);
    }

    public void deleteUser(User user) {
        userDao.delete(user);
    }

    public boolean checkUserStatus(User user) {
        if (user.getUserStatus().equals(UserStatus.RED)) {
            return false;
        }
        return true;
    }

}
