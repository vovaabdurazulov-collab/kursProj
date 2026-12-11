package dao;

import database.DatabaseConnection;

import java.sql.*;

public class UserStatusDAO {

    // Установить статус онлайн
    public void setOnline(int userId) {

        String sql =
                "UPDATE users SET is_online = TRUE, " +
                        "last_seen = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Обновить время активности
    public void updateActivity(int userId) {

        String sql =
                "UPDATE users SET last_seen = CURRENT_TIMESTAMP " +
                        "WHERE id = ? AND is_online = TRUE";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Установить статус офлайн
    public void setOffline(int userId) {

        String sql =
                "UPDATE users SET is_online = FALSE, " +
                        "last_seen = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Проверка статуса
    public boolean isOnline(int userId) {

        String sql =
                "SELECT is_online FROM users WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getBoolean("is_online");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}