package service;

import dao.LanguageDAO;
import model.User;
import model.ProgrammingLanguage;

import java.sql.SQLException;
import java.util.List;

public class LanguageService {

    private final LanguageDAO dao = new LanguageDAO();

    private void checkEditor(User user) {
        if (user == null || !user.isActive()) {
            throw new SecurityException("Пользователь не авторизован!");
        }

        if (!user.getRole().equals("ADMIN") &&
                !user.getRole().equals("EDITOR")) {
            throw new SecurityException(
                    "Недостаточно прав для изменения справочника!"
            );
        }
    }

    public List<ProgrammingLanguage> getAll(User user)
            throws SQLException {

        if (user == null || !user.isActive()) {
            throw new SecurityException("Нет доступа!");
        }

        return dao.getAllLanguages();
    }

    public List<String> getCategories(User user)
            throws SQLException {

        if (user == null || !user.isActive()) {
            throw new SecurityException("Нет доступа!");
        }

        return dao.getCategories();
    }

    // Добавление без фотографии
    public boolean add(User user, String name, int year,
                       String author, String category,
                       String description, String code)
            throws SQLException {

        return add(user, name, year, author, category,
                description, code, null);
    }

    // Добавление с фотографией
    public boolean add(User user, String name, int year,
                       String author, String category,
                       String description, String code,
                       byte[] photo) throws SQLException {

        checkEditor(user);
        validate(name, year, author, category);

        return dao.addLanguage(name.trim(), year, author.trim(),
                category, description, code);
    }

    // Редактирование без изменения фотографии
    public boolean update(User user, int id,
                          String name, int year,
                          String author, String category,
                          String description, String code)
            throws SQLException {

        checkEditor(user);
        validate(name, year, author, category);

        return dao.updateLanguage(
                id, name.trim(), year, author.trim(),
                category, description, code);
    }


    public boolean delete(User user, int id)
            throws SQLException {

        checkEditor(user);
        return dao.deleteLanguage(id);
    }

    private void validate(String name, int year,
                          String author, String category) {

        if (name == null || name.isBlank() ||
                author == null || author.isBlank() ||
                category == null || category.isBlank()) {

            throw new IllegalArgumentException(
                    "Заполните обязательные поля!"
            );
        }

        if (name.length() > 100 || author.length() > 150) {
            throw new IllegalArgumentException(
                    "Слишком длинное название или имя автора!"
            );
        }

        if (year < 1950 || year > 2100) {
            throw new IllegalArgumentException(
                    "Проверьте год создания языка!"
            );
        }
    }
}