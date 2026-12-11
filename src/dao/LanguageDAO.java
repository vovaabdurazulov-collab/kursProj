package dao;

import database.DatabaseConnection;
import model.ProgrammingLanguage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LanguageDAO {

    // Получение всех языков вместе с фотографиями
    public List<ProgrammingLanguage> getAllLanguages()
            throws SQLException {

        List<ProgrammingLanguage> languages = new ArrayList<>();

        String sql =
                "SELECT p.*, c.category_name " +
                        "FROM programming_languages p " +
                        "LEFT JOIN categories c ON p.category_id = c.id " +
                        "ORDER BY p.name";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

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

        return languages;
    }

    // Получение категорий
    public List<String> getCategories() throws SQLException {

        List<String> categories = new ArrayList<>();

        String sql =
                "SELECT category_name FROM categories " +
                        "ORDER BY category_name";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(rs.getString("category_name"));
            }
        }

        return categories;
    }

    // Добавление без фотографии — старый метод
    public boolean addLanguage(
            String name,
            int year,
            String author,
            String category,
            String description,
            String exampleCode) throws SQLException {

        String sql =
                "INSERT INTO programming_languages " +
                        "(name, year_created, author, category_id, description, example_code) " +
                        "VALUES (?, ?, ?, " +
                        "(SELECT id FROM categories WHERE category_name = ?), ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, year);
            ps.setString(3, author);
            ps.setString(4, category);
            ps.setString(5, description);
            ps.setString(6, exampleCode);

            return ps.executeUpdate() == 1;
        }
    }

    // Редактирование без изменения фотографии
    public boolean updateLanguage( int id,
            String name,
            int year,
            String author,
            String category,
            String description,
            String exampleCode) throws SQLException {

        String sql =
                "UPDATE programming_languages SET " +
                        "name = ?, year_created = ?, author = ?, " +
                        "category_id = (SELECT id FROM categories " +
                        "WHERE category_name = ?), " +
                        "description = ?, example_code = ? " +
                        "WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, year);
            ps.setString(3, author);
            ps.setString(4, category);
            ps.setString(5, description);
            ps.setString(6, exampleCode);
            ps.setInt(7, id);

            return ps.executeUpdate() == 1;
        }
    }



    // Получение фотографии отдельного языка


    // Удаление языка
    public boolean deleteLanguage(int id) throws SQLException {

        String sql =
                "DELETE FROM programming_languages WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() == 1;
        }
    }
}