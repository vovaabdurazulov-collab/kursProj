package dao;

import database.DatabaseConnection;
import model.PrivateMessage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrivateChatDAO {

    // Получение или создание диалога
    public int getOrCreateConversation(
            int user1,
            int user2
    ) throws SQLException {

        int first = Math.min(user1, user2);
        int second = Math.max(user1, user2);

        String insert =
                "INSERT INTO private_conversations " +
                        "(user1_id, user2_id) VALUES (?, ?) " +
                        "ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(insert)) {

            ps.setInt(1, first);
            ps.setInt(2, second);

            ps.executeUpdate();

            try (ResultSet rs = ps.executeQuery(
                    "SELECT id FROM private_conversations " +
                            "WHERE user1_id = " + first +
                            " AND user2_id = " + second)) {

                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        throw new SQLException("Не удалось получить ID диалога");
    }

    // Отправка сообщения
    public boolean sendMessage(
            int conversationId,
            int senderId,
            int recipientId,
            String message
    ) throws SQLException {

        String sql =
                "INSERT INTO private_messages " +
                        "(conversation_id, sender_id, recipient_id, message) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, conversationId);
            ps.setInt(2, senderId);
            ps.setInt(3, recipientId);
            ps.setString(4, message);

            return ps.executeUpdate() == 1;
        }
    }

    // Получение переписки
    public List<PrivateMessage> getConversation(
            int conversationId
    ) throws SQLException {

        List<PrivateMessage> messages = new ArrayList<>();

        String sql =
                "SELECT pm.id, pm.conversation_id, " +
                        "pm.sender_id, pm.recipient_id, " +
                        "u.username, pm.message, " +
                        "pm.created_at, pm.is_read " +
                        "FROM private_messages pm " +
                        "JOIN users u ON pm.sender_id = u.id " +
                        "WHERE pm.conversation_id = ? " +
                        "ORDER BY pm.id ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, conversationId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    messages.add(new PrivateMessage(
                            rs.getInt("id"),
                            rs.getInt("conversation_id"),
                            rs.getInt("sender_id"),
                            rs.getInt("recipient_id"),
                            rs.getString("username"),
                            rs.getString("message"),
                            rs.getTimestamp("created_at"),
                            rs.getBoolean("is_read")
                    ));
                }
            }
        }

        return messages;
    }

    // Отметить входящие сообщения как прочитанные
    public void markMessagesAsRead(
            int conversationId,
            int userId
    ) throws SQLException {

        String sql =
                "UPDATE private_messages " +
                        "SET is_read = TRUE " +
                        "WHERE conversation_id = ? " +
                        "AND recipient_id = ? " +
                        "AND is_read = FALSE";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, conversationId);
            ps.setInt(2, userId);

            ps.executeUpdate();
        }
    }

    // Количество непрочитанных сообщений
    public int getUnreadCount(
            int userId,
            int conversationId
    ) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM private_messages " +
                        "WHERE recipient_id = ? " +
                        "AND conversation_id = ? " +
                        "AND is_read = FALSE";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, conversationId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // Удаление собственного сообщения
    public boolean deleteMessage(
            int messageId,
            int senderId
    ) throws SQLException {

        String sql =
                "DELETE FROM private_messages " +
                        "WHERE id = ? AND sender_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, messageId);
            ps.setInt(2, senderId);

            return ps.executeUpdate() == 1;
        }
    }
}