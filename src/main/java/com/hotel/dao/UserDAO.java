package com.hotel.dao;

import com.hotel.model.User;

public interface UserDAO {

    User authenticate(String username, String password);
}