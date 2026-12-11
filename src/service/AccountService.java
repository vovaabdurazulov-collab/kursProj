
package service;

import dao.UserDAO;
import model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.nio.charset.StandardCharsets;

public class AccountService {

    private final UserDAO userDAO = new UserDAO();

    public boolean updateAccount(
            User user,
            String username,
            String login,
            String newPassword
    ) throws SQLException {

        if (user == null || username == null || login == null
                || newPassword == null) {
            return false;
        }

        username = username.trim();
        login = login.trim();

        if (username.isEmpty() || username.length() > 100) {
            return false;
        }

        if (!login.matches("[a-zA-Z0-9_]{3,50}")) {
            return false;
        }

        // Проверяем, не занят ли логин другим пользователем
        if (userDAO.loginExistsForAnotherUser(
                login, user.getId())) {
            return false;
        }

        String passwordHash = null;

        // Если пароль введён, проверяем и хешируем его
        if (!newPassword.isEmpty()) {

            if (newPassword.length() < 8 ||
                    newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
                return false;
            }

            passwordHash = BCrypt.hashpw(
                    newPassword,
                    BCrypt.gensalt(12)
            );
        }

        boolean updated = userDAO.updateProfile(
                user.getId(),
                username,
                login,
                passwordHash
        );

        if (updated) {
            // Обновляем объект текущей сессии
            user.setUsername(username);
            user.setLogin(login);
        }

        return updated;
    }
}
