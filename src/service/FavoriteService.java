
package service;

import dao.FavoriteDAO;
import model.User;
import model.ProgrammingLanguage;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

public class FavoriteService {

    private final FavoriteDAO dao = new FavoriteDAO();

    private void checkUser(User user) {

        if (user == null || !user.isActive()) {
            throw new SecurityException(
                    "Пользователь не авторизован!"
            );
        }
    }

    // Добавление
    public boolean add(User user, int languageId)
            throws SQLException {

        checkUser(user);

        return dao.addFavorite(user.getId(), languageId);
    }

    // Удаление
    public boolean remove(User user, int languageId)
            throws SQLException {

        checkUser(user);

        return dao.removeFavorite(user.getId(), languageId);
    }

    // Проверка
    public boolean isFavorite(User user, int languageId)
            throws SQLException {

        checkUser(user);

        return dao.isFavorite(user.getId(), languageId);
    }

    // Получение списка
    public List<ProgrammingLanguage> getFavorites(User user)
            throws SQLException {

        checkUser(user);

        return dao.getFavorites(user.getId());
    }

    public Set<Integer> getFavoriteIds(User user)
            throws SQLException {

        if (user == null || !user.isActive()) {
            throw new SecurityException("Нет доступа!");
        }

        return dao.getFavoriteIds(user.getId());
    }
}
