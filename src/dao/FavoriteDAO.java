
package dao;

import database.DatabaseConnection;
import model.ProgrammingLanguage;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoriteDAO {

    // Добавление в избранное
    public boolean addFavorite(int userId, int languageId)
            throws SQLException {

        String sql =
                "INSERT INTO favorites (user_id, language_id) " +
                        "VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, languageId);

            return ps.executeUpdate() == 1;
        }
    }

    // Удаление из избранного
    public boolean removeFavorite(int userId, int languageId)
            throws SQLException {

        String sql =
                "DELETE FROM favorites " +
                        "WHERE user_id = ? AND language_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, languageId);

            return ps.executeUpdate() == 1;
        }
    }

    // Проверка наличия в избранном
    public boolean isFavorite(int userId, int languageId)
            throws SQLException {

        String sql =
                "SELECT 1 FROM favorites " +
                        "WHERE user_id = ? AND language_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, languageId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Получение избранных языков
    public List<ProgrammingLanguage> getFavorites(int userId)
            throws SQLException {

        List<ProgrammingLanguage> languages = new ArrayList<>();

        String sql =
                "SELECT p.*, c.category_name " +
                        "FROM favorites f " +
                        "JOIN programming_languages p " +
                        "ON f.language_id = p.id " +
                        "LEFT JOIN categories c " +
                        "ON p.category_id = c.id " +
                        "WHERE f.user_id = ? " +
                        "ORDER BY f.created_at DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    languages.add(new ProgrammingLanguage(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("year_created"),
                            rs.getString("author"),
                            rs.getInt("category_id"),
                            rs.getString("category_name"),
                            rs.getString("description"),
                            rs.getString("example_code")
                    ));
                }
            }
        }

        return languages;
    }

    public Set<Integer> getFavoriteIds(int userId)
            throws SQLException {

        Set<Integer> favoriteIds = new HashSet<>();

        String sql =
                "SELECT language_id FROM favorites WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    favoriteIds.add(rs.getInt("language_id"));
                }
            }
        }

        return favoriteIds;
    }
}
