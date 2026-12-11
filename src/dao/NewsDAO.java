
package dao;

import database.DatabaseConnection;
import model.News;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NewsDAO {

    // Получение всех новостей
    public List<News> getAllNews() throws SQLException {

        List<News> newsList = new ArrayList<>();

        String sql = "SELECT id, title, content, author, author_id, created_at, image " +
                "FROM news ORDER BY created_at DESC, id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                News news = new News(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getString("author"),
                        rs.getTimestamp("created_at")
                );

                int authorId = rs.getInt("author_id");

                if (rs.wasNull()) {
                    authorId = 0;
                }

                news.setAuthorId(authorId);
                news.setImage(rs.getBytes("image"));

                newsList.add(news);
            }
        }

        return newsList;
    }

    // Добавление новости
    public boolean addNews(News news) throws SQLException {

        String sql = "INSERT INTO news " +
                "(title, content, author, author_id, image) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, news.getTitle());
            ps.setString(2, news.getContent());
            ps.setString(3, news.getAuthor());

            if (news.getAuthorId() > 0) {
                ps.setInt(4, news.getAuthorId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            if (news.getImage() != null) {
                ps.setBytes(5, news.getImage());
            } else {
                ps.setNull(5, Types.BLOB);
            }

            return ps.executeUpdate() == 1;
        }
    }

    // Редактирование новости
    public boolean updateNews(News news) throws SQLException {

        String sql = "UPDATE news SET title = ?, content = ?, image = ? "
                + "WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, news.getTitle());
            ps.setString(2, news.getContent());

            if (news.getImage() != null) {
                ps.setBytes(3, news.getImage());
            } else {
                ps.setNull(3, java.sql.Types.BLOB);
            }

            ps.setInt(4, news.getId());

            return ps.executeUpdate() == 1;
        }
    }

    // Удаление новости
    public boolean deleteNews(int id) throws SQLException {

        String sql = "DELETE FROM news WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() == 1;
        }
    }
}
