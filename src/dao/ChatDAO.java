package dao;

import database.DatabaseConnection;
import model.ChatMessage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ChatDAO {

    // Получение последних сообщений

    public List<ChatMessage> getRecentMessages(int limit) {

        List<ChatMessage> messages = new ArrayList<>();

        String sql =
                "SELECT * FROM (" +
                        " SELECT m.id, m.user_id, u.username, u.is_online, " +
                        " m.message, m.created_at " +
                        " FROM chat_messages m " +
                        " JOIN users u ON m.user_id = u.id " +
                        " ORDER BY m.id DESC LIMIT ?" +
                        ") AS recent_messages " +
                        "ORDER BY id ASC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    messages.add(new ChatMessage(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("message"),
                            rs.getTimestamp("created_at"),
                            rs.getBoolean("is_online"),
                            rs.getInt("user_id")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return messages;
    }


    // Получение новых сообщений
    // Получение новых сообщений

    public List<ChatMessage> getMessagesAfter(int lastId) {

        List<ChatMessage> messages = new ArrayList<>();

        String sql =
                "SELECT m.id, m.user_id, u.username, u.is_online, " +
                        "m.message, m.created_at " +
                        "FROM chat_messages m " +
                        "JOIN users u ON m.user_id = u.id " +
                        "WHERE m.id > ? " +
                        "ORDER BY m.id ASC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, lastId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    messages.add(new ChatMessage(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("message"),
                            rs.getTimestamp("created_at"),
                            rs.getBoolean("is_online"),
                            rs.getInt("user_id")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return messages;
    }


    // Отправка сообщения
    public boolean addMessage(int userId, String message) {

        String sql =
                "INSERT INTO chat_messages (user_id, message) " +
                        "VALUES (?, ?)";

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, message);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean deleteMessage(int messageId) {
        String sql = "DELETE FROM chat_messages WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, messageId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int countUserMessages(int userId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM chat_messages WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }
}