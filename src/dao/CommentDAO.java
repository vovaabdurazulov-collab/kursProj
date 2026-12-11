package dao;

import database.DatabaseConnection;
import model.Comment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentDAO {

    // Получение комментариев конкретной новости
    public List<Comment> getCommentsByNewsId(int newsId)
            throws SQLException {

        List<Comment> comments = new ArrayList<>();

        String sql =
                "SELECT c.id, c.news_id, c.user_id, " +
                        "u.username, c.content, c.created_at " +
                        "FROM comments c " +
                        "JOIN users u ON c.user_id = u.id " +
                        "WHERE c.news_id = ? " +
                        "ORDER BY c.created_at ASC, c.id ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, newsId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Comment comment = new Comment(
                            rs.getInt("id"),
                            rs.getInt("news_id"),
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("content"),
                            rs.getTimestamp("created_at")
                    );

                    comments.add(comment);
                }
            }
        }

        return comments;
    }

    // Добавление комментария
    public boolean addComment(Comment comment)
            throws SQLException {

        String sql =
                "INSERT INTO comments " +
                        "(news_id, user_id, content) " +
                        "VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, comment.getNewsId());
            ps.setInt(2, comment.getUserId());
            ps.setString(3, comment.getContent());

            return ps.executeUpdate() == 1;
        }
    }

    // Удаление комментария
    public boolean deleteComment(int commentId, int userId)
            throws SQLException {

        String sql =
                "DELETE FROM comments " +
                        "WHERE id = ? AND user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, commentId);
            ps.setInt(2, userId);

            return ps.executeUpdate() == 1;
        }
    }

    // Удаление любого комментария администратором
    public boolean deleteCommentByAdmin(int commentId)
            throws SQLException {

        String sql = "DELETE FROM comments WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, commentId);

            return ps.executeUpdate() == 1;
        }
    }
}