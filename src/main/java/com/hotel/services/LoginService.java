package com.hotel.services;

import com.hotel.dao.UserDAO;
import com.hotel.dao.UserDAOImpl;
import com.hotel.model.User;

public class LoginService {

    private final UserDAO userDAO;

    public LoginService() {
        this.userDAO = new UserDAOImpl();
    }

    public boolean login(String username, String password) {
        if (username == null || username.isBlank()) {
            return false;
        }

        if (password == null || password.isBlank()) {
            return false;
        }

        User user = userDAO.authenticate(username, password);

        return user != null;
    }
}