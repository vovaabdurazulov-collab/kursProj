package dao;

import database.DatabaseConnection;
import model.User;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class UserDAO {

    // Проверка существования логина
    public boolean loginExists(String login)
            throws SQLException {

        String sql = "SELECT id FROM users WHERE login = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, login);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Регистрация пользователя
    public boolean register(String username,
                            String login,
                            String passwordHash)
            throws SQLException {

        String sql = "INSERT INTO users " +
                "(username, login, password, role) " +
                "VALUES (?, ?, ?, 'USER')";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, login);
            ps.setString(3, passwordHash);

            return ps.executeUpdate() == 1;
        }
    }

    // Получение пользователя по логину
    public User findByLogin(String login)
            throws SQLException {

        String sql = "SELECT id, username, login, role, is_active " +
                "FROM users WHERE login = ? AND is_active = TRUE";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, login);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("login"),
                            rs.getString("role"),
                            rs.getBoolean("is_active")
                    );
                }
            }
        }

        return null;
    }

    public String getPasswordHash(String login)
            throws SQLException {

        String sql = "SELECT password FROM users " +
                "WHERE login = ? AND is_active = TRUE";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, login);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("password");
                }
            }
        }

        return null;
    }
    public List<User> getAllUsers() throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = "SELECT id, username, login, role, is_active " +
                "FROM users ORDER BY id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("login"),
                        rs.getString("role"),
                        rs.getBoolean("is_active")
                ));
            }
        }

        return users;
    }
    public boolean updateRole(int id, String role)
            throws SQLException {

        String sql = "UPDATE users SET role = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, role);
            ps.setInt(2, id);

            return ps.executeUpdate() == 1;
        }
    }
    public boolean setActive(int id, boolean active)
            throws SQLException {

        String sql = "UPDATE users SET is_active = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setInt(2, id);

            return ps.executeUpdate() == 1;
        }
    }
    public boolean deleteUser(int id) throws SQLException {

        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() == 1;
        }
    }
    public int countActiveAdmins() throws SQLException {

        String sql = "SELECT COUNT(*) FROM users " +
                "WHERE role = 'ADMIN' AND is_active = TRUE";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    public User findById(int id) throws SQLException {

        String sql = "SELECT id, username, login, role, is_active " +
                "FROM users WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("login"),
                            rs.getString("role"),
                            rs.getBoolean("is_active")
                    );
                }
            }
        }

        return null;
    }

    // Проверка логина другого пользователя
    public boolean loginExistsForAnotherUser(
            String login, int userId
    ) throws SQLException {

        String sql = "SELECT id FROM users WHERE login = ? AND id <> ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Обновление данных аккаунта
    public boolean updateProfile(
            int userId,
            String username,
            String login,
            String passwordHash
    ) throws SQLException {

        String sql;

        if (passwordHash == null || passwordHash.isEmpty()) {
            sql = "UPDATE users SET username = ?, login = ? WHERE id = ?";
        } else {
            sql = "UPDATE users SET username = ?, login = ?, " +
                    "password = ? WHERE id = ?";
        }

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, login);

            if (passwordHash == null || passwordHash.isEmpty()) {
                ps.setInt(3, userId);
            } else {
                ps.setString(3, passwordHash);
                ps.setInt(4, userId);
            }

            return ps.executeUpdate() == 1;
        }
    }
}