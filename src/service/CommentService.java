package service;

import dao.CommentDAO;
import model.Comment;
import model.User;

import java.sql.SQLException;
import java.util.List;

public class CommentService {

    private final CommentDAO commentDAO = new CommentDAO();

    // Получение комментариев
    public List<Comment> getComments(int newsId)
            throws SQLException {

        if (newsId <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID новости!"
            );
        }

        return commentDAO.getCommentsByNewsId(newsId);
    }

    // Добавление комментария
    public boolean addComment(User user,
                              int newsId,
                              String content)
            throws SQLException {

        checkUser(user);

        if (newsId <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID новости!"
            );
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Введите текст комментария!"
            );
        }

        if (content.trim().length() > 2000) {
            throw new IllegalArgumentException(
                    "Комментарий не должен превышать 2000 символов!"
            );
        }

        Comment comment = new Comment(
                newsId,
                user.getId(),
                content.trim()
        );

        return commentDAO.addComment(comment);
    }

    // Удаление собственного комментария
    public boolean deleteComment(User user, int commentId)
            throws SQLException {

        checkUser(user);

        if (commentId <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID комментария!"
            );
        }

        if ("ADMIN".equals(user.getRole())) {
            return commentDAO.deleteCommentByAdmin(commentId);
        }

        return commentDAO.deleteComment(
                commentId,
                user.getId()
        );
    }

    // Проверка пользователя
    private void checkUser(User user) {

        if (user == null || !user.isActive()) {
            throw new SecurityException(
                    "Необходимо авторизоваться!"
            );
        }
    }
}