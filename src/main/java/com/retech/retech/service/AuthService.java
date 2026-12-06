package com.retech.retech.service;

import com.retech.retech.dao.UserDAO;
import com.retech.retech.model.User;
import com.retech.retech.util.PasswordUtil;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Checks login credentials against the stored (hashed) passwords.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * @return the matching user, or empty if the username does not exist or the password is wrong
     */
    public Optional<User> login(String username, String password) throws SQLException {
        Optional<User> user = userDAO.findByUsername(username);
        if (user.isPresent() && PasswordUtil.verify(password, user.get().getPasswordHash())) {
            return user;
        }
        return Optional.empty();
    }
}
