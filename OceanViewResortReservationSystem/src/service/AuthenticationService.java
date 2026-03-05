package service;

import dao.UserDAO;

public class AuthenticationService {
    private final UserDAO userDAO = new UserDAO();

    public boolean login(String username, String password) {
        if (username == null || username.trim().isEmpty()) return false;
        if (password == null || password.trim().isEmpty()) return false;

        return userDAO.validateLogin(username.trim(), password.trim());
    }
}