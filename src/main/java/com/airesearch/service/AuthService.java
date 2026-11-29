package com.airesearch.service;

import com.airesearch.dao.UserDao;
import com.airesearch.model.User;
import java.sql.SQLException;
import java.util.Optional;

public class AuthService {
    private final UserDao users = new UserDao();
    public Optional<User> login(String email,String password) throws SQLException {
        if(email==null || password==null || email.length()>190 || password.length()>200) return Optional.empty();
        return users.authenticate(email.strip().toLowerCase(),password);
    }
}
