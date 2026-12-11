
package service;

import dao.NewsDAO;
import model.News;
import model.User;

import java.sql.SQLException;
import java.util.List;

public class NewsService {

    private final NewsDAO newsDAO = new NewsDAO();

    // Получение новостей
    public List<News> getAllNews() throws SQLException {
        return newsDAO.getAllNews();
    }

    // Проверка администратора
    private void checkAdmin(User user) {

        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new SecurityException(
                    "Недостаточно прав для управления новостями!"
            );
        }

        if (!user.isActive()) {
            throw new SecurityException(
                    "Заблокированный пользователь не может публиковать новости!"
            );
        }
    }

    // Добавление новости без фотографии
    public boolean addNews(
            User user,
            String title,
            String content
    ) throws SQLException {

        return addNews(user, title, content, null);
    }

    // Добавление новости с фотографией
    public boolean addNews(
            User user,
            String title,
            String content,
            byte[] image
    ) throws SQLException {

        checkAdmin(user);
        validate(title, content);

        News news = new News(
                title.trim(),
                content.trim(),
                user.getUsername()
        );

        // Сохраняем ID автора
        news.setAuthorId(user.getId());

        // Сохраняем фотографию
        news.setImage(image);

        return newsDAO.addNews(news);
    }

    // Редактирование
    public boolean updateNews(User user, News news)
            throws SQLException {

        checkAdmin(user);

        if (news == null || news.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Некорректная новость"
            );
        }

        validate(news.getTitle(), news.getContent());

        return newsDAO.updateNews(news);
    }

    // Удаление
    public boolean deleteNews(User user, int id)
            throws SQLException {

        checkAdmin(user);

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID"
            );
        }

        return newsDAO.deleteNews(id);
    }

    // Проверка данных
    private void validate(String title, String content) {

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Введите заголовок новости!"
            );
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Введите текст новости!"
            );
        }

        if (title.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "Заголовок не должен превышать 255 символов!"
            );
        }
    }
}
