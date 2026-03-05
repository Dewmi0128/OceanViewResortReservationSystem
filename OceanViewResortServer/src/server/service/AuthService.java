package server.service;

import server.dao.AuthDAO;

public class AuthService {

    private final AuthDAO authDAO = new AuthDAO();

    public boolean login(String username, String password) {
        if (username == null || username.trim().isEmpty()) return false;
        if (password == null || password.trim().isEmpty()) return false;

        return authDAO.validateLogin(username.trim(), password.trim());
    }
}