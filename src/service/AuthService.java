package service;

import dao.UserDAO;
import model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.nio.charset.StandardCharsets;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public boolean register(String username,
                            String login,
                            String password)
            throws SQLException {

        if (username == null || login == null ||
                password == null) {
            return false;
        }

        username = username.trim();
        login = login.trim();

        if (username.isEmpty() || login.isEmpty()) {
            return false;
        }

        if (!login.matches("[a-zA-Z0-9_]{3,50}")) {
            return false;
        }

        if (password.length() < 8 ||
                password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return false;
        }

        if (userDAO.loginExists(login)) {
            return false;
        }

        String hash = BCrypt.hashpw(
                password,
                BCrypt.gensalt(12)
        );

        return userDAO.register(username, login, hash);
    }

    public User login(String login, String password)
            throws SQLException {

        if (login == null || password == null ||
                password.getBytes(
                        java.nio.charset.StandardCharsets.UTF_8
                ).length > 72) {
            return null;
        }

        String hash = userDAO.getPasswordHash(login.trim());

        if (hash == null) {
            return null;
        }

        if (!BCrypt.checkpw(password, hash)) {
            return null;
        }

        return userDAO.findByLogin(login.trim());
    }
}